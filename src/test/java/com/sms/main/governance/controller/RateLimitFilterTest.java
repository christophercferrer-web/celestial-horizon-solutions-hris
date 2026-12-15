package com.sms.main.governance.controller;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitFilterTest {

    @Test
    void allowsRequestsUpToLimitAndRejectsTheNextRequest() throws Exception {
        RateLimitFilter rateLimit = new RateLimitFilter();
        MockHttpServletRequest request = request("/api/test", "192.0.2.1");

        for (int i = 0; i < 200; i++) {
            assertThat(rateLimit.preHandle(request, new MockHttpServletResponse(), new Object())).isTrue();
        }

        MockHttpServletResponse response = new MockHttpServletResponse();
        assertThat(rateLimit.preHandle(request, response, new Object())).isFalse();
        assertThat(response.getStatus()).isEqualTo(429);
        assertThat(response.getHeader("Retry-After")).isNotNull();
        assertThat(response.getContentAsString()).contains("Rate limit exceeded");
    }

    @Test
    void tracksPathsAndClientAddressesIndependentlyAndSkipsStaticFiles() throws Exception {
        RateLimitFilter rateLimit = new RateLimitFilter();

        for (int i = 0; i < 200; i++) {
            assertThat(rateLimit.preHandle(request("/api/test", "192.0.2.1"),
                    new MockHttpServletResponse(), new Object())).isTrue();
        }

        assertThat(rateLimit.preHandle(request("/api/other", "192.0.2.1"),
                new MockHttpServletResponse(), new Object())).isTrue();
        assertThat(rateLimit.preHandle(request("/api/test", "192.0.2.2"),
                new MockHttpServletResponse(), new Object())).isTrue();
        assertThat(rateLimit.preHandle(request("/assets/app.css", "192.0.2.1"),
                new MockHttpServletResponse(), new Object())).isTrue();
    }

    private static MockHttpServletRequest request(String path, String remoteAddress) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath(path);
        request.setRemoteAddr(remoteAddress);
        return request;
    }
}
