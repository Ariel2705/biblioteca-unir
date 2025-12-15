package com.example.biblioteca.security;

import com.auth0.jwt.interfaces.DecodedJWT;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.servlet.FilterChain;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class SecurityTests {

    @AfterEach
    void clearContext() {
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    @Test
    void jwtUtil_generate_and_validate_token() throws Exception {
        JwtUtil util = new JwtUtil();
        // set private fields via reflection
        Field secret = JwtUtil.class.getDeclaredField("secret");
        secret.setAccessible(true);
        secret.set(util, "test-secret-123");

        Field exp = JwtUtil.class.getDeclaredField("expirationMs");
        exp.setAccessible(true);
        exp.set(util, 60_000L);

        String token = util.generateToken("john", "ROLE_USER");
        assertNotNull(token);

        var decoded = util.validateToken(token);
        assertEquals("john", decoded.getSubject());
        assertEquals("ROLE_USER", decoded.getClaim("role").asString());
    }

    @Test
    void jwtFilter_sets_authentication_when_valid_token() throws Exception {
        JwtUtil jwtUtil = Mockito.mock(JwtUtil.class);
        com.example.biblioteca.service.UserService userService = Mockito.mock(com.example.biblioteca.service.UserService.class);

        JwtFilter filter = new JwtFilter(jwtUtil, userService);

        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse resp = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        // mock decoded jwt
        DecodedJWT decoded = mock(DecodedJWT.class);
        when(decoded.getSubject()).thenReturn("alice");
        when(jwtUtil.validateToken(anyString())).thenReturn(decoded);

        UserDetails ud = User.withUsername("alice").password("x").roles("USER").build();
        when(userService.loadUserByUsername("alice")).thenReturn(ud);

        req.addHeader("Authorization", "Bearer sometoken");

        filter.doFilter(req, resp, chain);

        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("alice", auth.getName());
        verify(chain).doFilter(req, resp);
    }
}
