package org.delcom.app.interceptors;

import org.delcom.app.configs.AuthContext;
import org.delcom.app.entities.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthInterceptorTests {

    @Mock
    private AuthContext authContext;

    @InjectMocks
    private AuthInterceptor authInterceptor;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    // ===== helper =====

    private HttpServletRequest mockRequestWithPath(String path) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn(path);
        return request;
    }

    private HttpServletResponse mockResponse() {
        return mock(HttpServletResponse.class);
    }

    private void setAuthentication(Authentication authentication) {
        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(context);
    }

    // ===== endpoint publik (isPublicEndpoint) =====

    @Test
    void preHandle_publicAuthPath_returnsTrue() throws Exception {
        HttpServletRequest request = mockRequestWithPath("/auth/login");
        HttpServletResponse response = mockResponse();

        boolean result = authInterceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verifyNoInteractions(authContext);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    void preHandle_publicStaticAssets_returnsTrue() throws Exception {
        String[] publicPaths = {
                "/css/style.css",
                "/js/app.js",
                "/assets/logo.png",
                "/",
                "/error"
        };

        for (String path : publicPaths) {
            HttpServletRequest request = mockRequestWithPath(path);
            HttpServletResponse response = mockResponse();

            boolean result = authInterceptor.preHandle(request, response, new Object());

            assertTrue(result);
            verify(response, never()).sendRedirect(anyString());
        }
    }

    // ===== protected path: belum login / tidak valid =====

    @Test
    void preHandle_protectedPath_noAuthentication_redirectsToLogin() throws Exception {
        HttpServletRequest request = mockRequestWithPath("/dashboard");
        HttpServletResponse response = mockResponse();

        setAuthentication(null); // auth == null

        boolean result = authInterceptor.preHandle(request, response, new Object());

        assertFalse(result);
        verify(response).sendRedirect("/auth/login");
        verifyNoInteractions(authContext);
    }

    @Test
    void preHandle_protectedPath_notAuthenticatedFlag_redirectsToLogin() throws Exception {
        HttpServletRequest request = mockRequestWithPath("/dashboard");
        HttpServletResponse response = mockResponse();

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(false); // isAuthenticated == false
        setAuthentication(auth);

        boolean result = authInterceptor.preHandle(request, response, new Object());

        assertFalse(result);
        verify(response).sendRedirect("/auth/login");
        verifyNoInteractions(authContext);
    }

    @Test
    void preHandle_protectedPath_anonymousAuthentication_redirectsToLogin() throws Exception {
        HttpServletRequest request = mockRequestWithPath("/dashboard");
        HttpServletResponse response = mockResponse();

        // authorities wajib minimal 1, tidak boleh kosong
        Collection<? extends GrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS"));

        AnonymousAuthenticationToken anonymousAuth =
                new AnonymousAuthenticationToken("key", "anonUser", authorities);
        setAuthentication(anonymousAuth);

        boolean result = authInterceptor.preHandle(request, response, new Object());

        assertFalse(result);
        verify(response).sendRedirect("/auth/login");
        verifyNoInteractions(authContext);
    }

    // ===== protected path: sudah login =====

    @Test
    void preHandle_protectedPath_authenticatedWithNonUserPrincipal_redirectsToLogin() throws Exception {
        HttpServletRequest request = mockRequestWithPath("/dashboard");
        HttpServletResponse response = mockResponse();

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn("stringPrincipal"); // bukan User
        setAuthentication(auth);

        boolean result = authInterceptor.preHandle(request, response, new Object());

        assertFalse(result);
        verify(response).sendRedirect("/auth/login");
        verifyNoInteractions(authContext);
    }

    @Test
    void preHandle_protectedPath_authenticatedWithUserPrincipal_setsAuthUserAndReturnsTrue() throws Exception {
        HttpServletRequest request = mockRequestWithPath("/dashboard");
        HttpServletResponse response = mockResponse();

        User user = new User();
        user.setId(UUID.randomUUID());

        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn(user); // instanceof User
        setAuthentication(auth);

        boolean result = authInterceptor.preHandle(request, response, new Object());

        assertTrue(result);
        verify(authContext).setAuthUser(user);
        verify(response, never()).sendRedirect(anyString());
    }
}
