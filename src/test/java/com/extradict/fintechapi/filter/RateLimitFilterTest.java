package com.extradict.fintechapi.filter;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class RateLimitFilterTest {

    @Test
    void allowsThreeHundredRequestsPerRemoteIpAndDoesNotTrustForwardedHeader()
            throws Exception {
        RateLimitFilter filter = new RateLimitFilter();
        FilterChain chain = mock(FilterChain.class);

        for (int i = 0; i < 300; i++) {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.setRemoteAddr("203.0.113.10");
            request.addHeader("X-Forwarded-For", "198.51.100." + (i + 1));
            filter.doFilterInternal(request, new MockHttpServletResponse(), chain);
        }

        MockHttpServletResponse rejectedResponse = new MockHttpServletResponse();
        MockHttpServletRequest rejectedRequest = new MockHttpServletRequest();
        rejectedRequest.setRemoteAddr("203.0.113.10");
        rejectedRequest.addHeader("X-Forwarded-For", "198.51.100.250");
        filter.doFilterInternal(rejectedRequest, rejectedResponse, chain);

        assertEquals(429, rejectedResponse.getStatus());
        verify(chain, times(300)).doFilter(any(), any());
    }
}
