package com.hris.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class PayrollAccessFilterTest {

    private final PayrollAccessFilter filter = new PayrollAccessFilter();

    @Test
    void allowsAuthorizedPayrollRole() throws Exception {
        MockHttpServletRequest request = request("/api/payroll/summaries");
        request.getSession().setAttribute("userId", 1L);
        request.getSession().setAttribute("role", "ACCOUNTANT");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNotNull(chain.getRequest());
        assertEquals(200, response.getStatus());
    }

    @Test
    void rejectsCashierFromPayrollApi() throws Exception {
        MockHttpServletRequest request = request("/api/payroll/employees");
        request.getSession().setAttribute("userId", 2L);
        request.getSession().setAttribute("role", "CASHIER");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(chain.getRequest());
        assertEquals(403, response.getStatus());
    }

    @Test
    void rejectsUnauthenticatedPayrollApiRequest() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request("/api/payroll"), response, new MockFilterChain());

        assertEquals(401, response.getStatus());
    }

    @Test
    void redirectsUnauthorizedRoleAwayFromPayrollPage() throws Exception {
        MockHttpServletRequest request = request("/hris/payroll-dashboard.html");
        request.getSession().setAttribute("userId", 3L);
        request.getSession().setAttribute("role", "TEACHER");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals("/hris/hr-dashboard.html", response.getRedirectedUrl());
    }

    @Test
    void redirectsUnauthenticatedUserToSignIn() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request("/hris/payroll.html"), response, new MockFilterChain());

        assertEquals("/hris/sign-in.html", response.getRedirectedUrl());
    }

    @Test
    void redirectsUnauthorizedRoleAwayFromBatchAndDetailsPages() throws Exception {
        for (String path : new String[] { "/hris/payroll-batch.html", "/hris/payroll-details.html" }) {
            MockHttpServletRequest request = request(path);
            request.getSession().setAttribute("userId", 3L);
            request.getSession().setAttribute("role", "CASHIER");
            MockHttpServletResponse response = new MockHttpServletResponse();

            filter.doFilter(request, response, new MockFilterChain());

            assertEquals("/hris/hr-dashboard.html", response.getRedirectedUrl());
        }
    }

    @Test
    void preservesEmployeeAccessToOwnPayslips() throws Exception {
        MockHttpServletRequest request = request("/api/payroll/mine");
        request.getSession().setAttribute("userId", 4L);
        request.getSession().setAttribute("role", "TEACHER");
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, new MockHttpServletResponse(), chain);

        assertNotNull(chain.getRequest());
    }

    private MockHttpServletRequest request(String servletPath) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath(servletPath);
        return request;
    }

}
