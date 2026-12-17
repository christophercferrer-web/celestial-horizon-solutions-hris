package com.hris.governance.config;

import com.hris.governance.controller.RateLimitFilter;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RateLimitConfigTest {

    @Test
    void testRateLimitConfigInstantiation() {
        RateLimitFilter filter = mock(RateLimitFilter.class);
        RateLimitConfig config = new RateLimitConfig(filter);
        assertNotNull(config);
    }

    @Test
    void testAddInterceptorsRegistersFilter() {
        RateLimitFilter filter = mock(RateLimitFilter.class);
        RateLimitConfig config = new RateLimitConfig(filter);
        InterceptorRegistry registry = mock(InterceptorRegistry.class);

        org.springframework.web.servlet.config.annotation.InterceptorRegistration registration =
                mock(org.springframework.web.servlet.config.annotation.InterceptorRegistration.class);
        when(registry.addInterceptor(filter)).thenReturn(registration);
        when(registration.addPathPatterns("/**")).thenReturn(registration);

        config.addInterceptors(registry);

        verify(registry).addInterceptor(filter);
        verify(registration).addPathPatterns("/**");
        verify(registration).excludePathPatterns("/**/*.css", "/**/*.js", "/**/*.png", "/**/*.jpg");
    }
}
