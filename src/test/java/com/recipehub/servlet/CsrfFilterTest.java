package com.recipehub.servlet;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CsrfFilterTest {
  private final CsrfFilter filter = new CsrfFilter();

  @Test
  void issuesSessionBoundTokenOnSafeRequest() throws Exception {
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    HttpSession session = mock(HttpSession.class);
    FilterChain chain = mock(FilterChain.class);
    when(request.getMethod()).thenReturn("GET");
    when(request.getServletPath()).thenReturn("/api/auth");
    when(request.getSession(true)).thenReturn(session);

    filter.doFilter(request, response, chain);

    verify(session).setAttribute(eq(CsrfFilter.SESSION_ATTRIBUTE), anyString());
    verify(response).setHeader(eq(CsrfFilter.HEADER_NAME),
      org.mockito.ArgumentMatchers.argThat(value -> Pattern.matches("[A-Za-z0-9_-]{43}", value)));
    verify(chain).doFilter(request, response);
  }

  @Test
  void doesNotCreateSessionsForOrdinaryReadOnlyEndpoints() throws Exception {
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    FilterChain chain = mock(FilterChain.class);
    when(request.getMethod()).thenReturn("GET");
    when(request.getServletPath()).thenReturn("/api/recipes");

    filter.doFilter(request, response, chain);

    verify(request, never()).getSession(true);
    verify(response, never()).setHeader(eq(CsrfFilter.HEADER_NAME), anyString());
    verify(chain).doFilter(request, response);
  }

  @Test
  void rejectsMissingOrInvalidTokensBeforeCallingEndpoint() throws Exception {
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    HttpSession session = mock(HttpSession.class);
    FilterChain chain = mock(FilterChain.class);
    when(request.getMethod()).thenReturn("POST");
    when(request.getSession(false)).thenReturn(session);
    when(session.getAttribute(CsrfFilter.SESSION_ATTRIBUTE)).thenReturn("expected-token");
    when(request.getHeader(CsrfFilter.HEADER_NAME)).thenReturn("attacker-token");

    filter.doFilter(request, response, chain);

    verify(response).sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token is missing or invalid.");
    verify(chain, never()).doFilter(request, response);
  }

  @Test
  void rejectsStateChangesWithoutSubmittedToken() throws Exception {
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    HttpSession session = mock(HttpSession.class);
    FilterChain chain = mock(FilterChain.class);
    when(request.getMethod()).thenReturn("POST");
    when(request.getSession(false)).thenReturn(session);
    when(session.getAttribute(CsrfFilter.SESSION_ATTRIBUTE)).thenReturn("session-token");

    filter.doFilter(request, response, chain);

    verify(response).sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token is missing or invalid.");
    verify(chain, never()).doFilter(request, response);
  }

  @Test
  void acceptsTheMatchingSessionToken() throws Exception {
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    HttpSession session = mock(HttpSession.class);
    FilterChain chain = mock(FilterChain.class);
    when(request.getMethod()).thenReturn("PATCH");
    when(request.getSession(false)).thenReturn(session);
    when(session.getAttribute(CsrfFilter.SESSION_ATTRIBUTE)).thenReturn("session-token");
    when(request.getHeader(CsrfFilter.HEADER_NAME)).thenReturn("session-token");

    filter.doFilter(request, response, chain);

    verify(response).setHeader(CsrfFilter.HEADER_NAME, "session-token");
    verify(chain).doFilter(request, response);
  }
}
