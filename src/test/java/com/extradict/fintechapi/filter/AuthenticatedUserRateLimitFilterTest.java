package com.extradict.fintechapi.filter;

import com.extradict.fintechapi.entity.User;
import com.extradict.fintechapi.security.UserPrincipal;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class AuthenticatedUserRateLimitFilterTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void limitsByUserIdAndAllowsAnotherUser() throws Exception {
        AuthenticatedUserRateLimitFilter filter =
                new AuthenticatedUserRateLimitFilter();
        FilterChain chain = mock(FilterChain.class);
        UserPrincipal firstUser = principal(UUID.randomUUID());

        for (int i = 0; i < 20; i++) {
            authenticate(firstUser);
            filter.doFilterInternal(
                    new MockHttpServletRequest(),
                    new MockHttpServletResponse(),
                    chain);
        }

        authenticate(firstUser);
        MockHttpServletResponse rejectedResponse = new MockHttpServletResponse();
        filter.doFilterInternal(
                new MockHttpServletRequest(),
                rejectedResponse,
                chain);
        assertEquals(429, rejectedResponse.getStatus());

        authenticate(principal(UUID.randomUUID()));
        MockHttpServletResponse otherUserResponse = new MockHttpServletResponse();
        filter.doFilterInternal(
                new MockHttpServletRequest(),
                otherUserResponse,
                chain);

        assertEquals(200, otherUserResponse.getStatus());
        verify(chain, times(21)).doFilter(any(), any());
    }

    private static UserPrincipal principal(UUID id) {
        User user = new User();
        user.setId(id);
        user.setEmail(id + "@example.test");
        user.setPassword("password");
        return new UserPrincipal(user);
    }

    private static void authenticate(UserPrincipal principal) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        principal, null, principal.getAuthorities()));
    }
}
