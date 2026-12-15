package com.sms.main.config;

import com.sms.main.people.entity.Payroll;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class PayrollAccessFilter extends OncePerRequestFilter {

    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "ACCOUNTANT", "FINANCE");
    private static final Set<String> PROTECTED_PAGES = Set.of(
            "/sca/payroll.html",
            "/sca/payroll-dashboard.html",
            "/sca/payroll-batch.html",
            "/sca/payroll-details.html",
            "/sca/payroll-employees.html",
            "/sca/payroll-credit-debit.html",
            "/sca/credit-debit-reference.html"
    );

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getServletPath();
        boolean protectedPage = PROTECTED_PAGES.contains(path);
        boolean protectedApi = isProtectedApi(path);

        if (!protectedPage && !protectedApi) {
            filterChain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        String role = normalizeRole(session == null ? null : session.getAttribute("role"));
        if (ALLOWED_ROLES.contains(role)) {
            filterChain.doFilter(request, response);
            return;
        }

        boolean loggedIn = session != null && session.getAttribute("userId") != null;
        if (protectedPage) {
            response.sendRedirect(request.getContextPath()
                    + (loggedIn ? "/sca/student-list.html" : "/sca/sign-in.html"));
            return;
        }

        response.setStatus(loggedIn
                ? HttpServletResponse.SC_FORBIDDEN
                : HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(loggedIn
                ? "{\"error\":\"Payroll access requires ADMIN, ACCOUNTANT, or FINANCE role\"}"
                : "{\"error\":\"Not logged in\"}");
    }

    private boolean isProtectedApi(String path) {
        if ("/api/payroll/mine".equals(path)) {
            return false;
        }
        return "/api/payroll".equals(path)
                || path.startsWith("/api/payroll/")
                || "/api/credit-debit-references".equals(path)
                || path.startsWith("/api/credit-debit-references/");
    }

    private String normalizeRole(Object role) {
        if (role == null) {
            return "";
        }
        String normalized = role.toString().trim().toUpperCase(Locale.ROOT);
        return normalized.startsWith("ROLE_") ? normalized.substring(5) : normalized;
    }
}