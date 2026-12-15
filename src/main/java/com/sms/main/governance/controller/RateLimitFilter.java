package com.sms.main.governance.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimitFilter implements HandlerInterceptor {

    private static final int MAX_REQUESTS = 200;
    private static final Duration WINDOW = Duration.ofMinutes(1);
    private static final String LIMIT_MESSAGE = "Rate limit exceeded. Please try again later.";

    private final ConcurrentHashMap<String, RequestWindow> requestWindows = new ConcurrentHashMap<>();
    private final AtomicLong nextCleanupAtMillis = new AtomicLong();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String path = request.getServletPath();
        if (isStaticResource(path)) {
            return true;
        }

        Instant now = Instant.now();
        String key = "ip:" + request.getRemoteAddr() + ":" + path;
        AtomicLong retryAfterSeconds = new AtomicLong();

        requestWindows.compute(key, (ignored, window) -> {
            RequestWindow activeWindow = window == null ? new RequestWindow() : window;
            retryAfterSeconds.set(activeWindow.tryAcquire(now, MAX_REQUESTS, WINDOW));
            return activeWindow;
        });

        cleanupExpiredWindows(now);

        long retryAfter = retryAfterSeconds.get();
        if (retryAfter == 0) {
            return true;
        }

        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader("Retry-After", Long.toString(retryAfter));
        response.setContentType("text/plain");
        response.getWriter().write(LIMIT_MESSAGE);
        return false;
    }

    private void cleanupExpiredWindows(Instant now) {
        long nowMillis = now.toEpochMilli();
        long cleanupAt = nextCleanupAtMillis.get();
        if (nowMillis < cleanupAt
                || !nextCleanupAtMillis.compareAndSet(cleanupAt, nowMillis + WINDOW.toMillis())) {
            return;
        }

        requestWindows.forEach((key, window) -> requestWindows.computeIfPresent(key, (ignored, current) -> {
            if (current != window || !current.expireRequestsBefore(now.minus(WINDOW))) {
                return current;
            }
            return null;
        }));
    }

    private static boolean isStaticResource(String path) {
        return path != null && (path.endsWith(".css") || path.endsWith(".js")
                || path.endsWith(".png") || path.endsWith(".jpg"));
    }

    private static final class RequestWindow {
        private final Deque<Instant> requests = new ArrayDeque<>();

        private long tryAcquire(Instant now, int maximumRequests, Duration window) {
            expireRequestsBefore(now.minus(window));
            if (requests.size() >= maximumRequests) {
                Instant retryAt = requests.peekFirst().plus(window);
                return Math.max(1, (long) Math.ceil(Duration.between(now, retryAt).toMillis() / 1000.0));
            }
            requests.addLast(now);
            return 0;
        }

        private boolean expireRequestsBefore(Instant cutoff) {
            while (!requests.isEmpty() && !requests.peekFirst().isAfter(cutoff)) {
                requests.removeFirst();
            }
            return requests.isEmpty();
        }
    }
}
