package com.recipehub.servlet;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

@WebFilter(urlPatterns = "/api/*")
public final class CsrfFilter implements Filter {
  static final String SESSION_ATTRIBUTE = CsrfFilter.class.getName() + ".token";
  static final String HEADER_NAME = "X-CSRF-Token";
  private static final SecureRandom RANDOM = new SecureRandom();

  @Override
  public void init(FilterConfig filterConfig) {}

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest httpRequest = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;
    httpResponse.setHeader("Cache-Control", "no-store");

    String method = httpRequest.getMethod();
    if (isSafeMethod(method)) {
      if ("GET".equals(method) && "/api/auth".equals(httpRequest.getServletPath())) {
        HttpSession session = httpRequest.getSession(true);
        httpResponse.setHeader(HEADER_NAME, tokenFor(session));
      }
      chain.doFilter(request, response);
      return;
    }

    HttpSession session = httpRequest.getSession(false);
    String token = session == null ? null : tokenFrom(session);
    String submitted = httpRequest.getHeader(HEADER_NAME);
    if (token == null || submitted == null || !constantTimeEquals(token, submitted)) {
      httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token is missing or invalid.");
      return;
    }

    httpResponse.setHeader(HEADER_NAME, token);
    chain.doFilter(request, response);
  }

  @Override
  public void destroy() {}

  private static boolean isSafeMethod(String method) {
    return "GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method);
  }

  private static String tokenFor(HttpSession session) {
    synchronized (session) {
      String token = tokenFrom(session);
      if (token == null) {
        token = rotate(session);
      }
      return token;
    }
  }

  static String rotate(HttpSession session) {
    synchronized (session) {
      byte[] bytes = new byte[32];
      RANDOM.nextBytes(bytes);
      String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
      session.setAttribute(SESSION_ATTRIBUTE, token);
      return token;
    }
  }

  private static String tokenFrom(HttpSession session) {
    Object token = session.getAttribute(SESSION_ATTRIBUTE);
    return token instanceof String value ? value : null;
  }

  private static boolean constantTimeEquals(String expected, String submitted) {
    return java.security.MessageDigest.isEqual(
      expected.getBytes(java.nio.charset.StandardCharsets.UTF_8),
      submitted.getBytes(java.nio.charset.StandardCharsets.UTF_8)
    );
  }
}
