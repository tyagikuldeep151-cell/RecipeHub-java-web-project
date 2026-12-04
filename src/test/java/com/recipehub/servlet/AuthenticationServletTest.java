package com.recipehub.servlet;

import com.recipehub.dao.UserDAO;
import com.recipehub.model.Role;
import com.recipehub.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthenticationServletTest {
  @Test
  void successfulLoginRotatesSessionIdAndStoresUserRole() throws Exception {
    AuthServlet servlet = new AuthServlet();
    UserDAO users = mock(UserDAO.class);
    setField(servlet, "users", users);
    User user = new User(42L, "Test Cook", "cook@example.test", Role.USER, "");
    when(users.authenticate("cook@example.test", "some-long-test-password")).thenReturn(Optional.of(user));
    HttpServletRequest request = request("""
      {"email":"cook@example.test","password":"some-long-test-password","action":"login","portal":"user"}
      """);
    HttpServletResponse response = response();
    HttpSession session = mock(HttpSession.class);
    when(request.getSession(true)).thenReturn(session);

    servlet.doPost(request, response);

    verify(request).changeSessionId();
    verify(session).setAttribute("userId", 42L);
    verify(session).setAttribute("role", "USER");
    verify(response).setHeader(eq(CsrfFilter.HEADER_NAME), anyString());
  }

  @Test
  void refusesAUserAccountAtTheAdminLoginPortal() throws Exception {
    AuthServlet servlet = new AuthServlet();
    UserDAO users = mock(UserDAO.class);
    setField(servlet, "users", users);
    when(users.authenticate("cook@example.test", "some-long-test-password"))
      .thenReturn(Optional.of(new User(42L, "Test Cook", "cook@example.test", Role.USER, "")));
    HttpServletRequest request = request("""
      {"email":"cook@example.test","password":"some-long-test-password","action":"login","portal":"admin"}
      """);
    HttpServletResponse response = response();

    servlet.doPost(request, response);

    verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
    verify(request, never()).getSession(true);
    verify(request, never()).changeSessionId();
  }

  @Test
  void rejectsLoginPasswordsLongerThanTheSupportedLimit() throws Exception {
    AuthServlet servlet = new AuthServlet();
    UserDAO users = mock(UserDAO.class);
    setField(servlet, "users", users);
    HttpServletRequest request = request(
      "{\"email\":\"cook@example.test\",\"password\":\"" + "x".repeat(129) + "\",\"action\":\"login\"}");
    HttpServletResponse response = response();

    servlet.doPost(request, response);

    verify(response).setStatus(HttpServletResponse.SC_BAD_REQUEST);
    verify(users, never()).authenticate(anyString(), anyString());
  }

  @Test
  void adminEndpointRejectsUnauthenticatedRequests() throws Exception {
    AdminServlet servlet = new AdminServlet();
    UserDAO users = mock(UserDAO.class);
    setField(servlet, "users", users);
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = response();
    when(request.getSession(false)).thenReturn(null);

    servlet.doGet(request, response);

    verify(response).sendError(HttpServletResponse.SC_FORBIDDEN,
      "Sign in with an admin account to continue");
    verify(users, never()).findById(anyLong());
  }

  @Test
  void adminEndpointRejectsAUserRoleSessionBeforeDatabaseLookup() throws Exception {
    AdminServlet servlet = new AdminServlet();
    UserDAO users = mock(UserDAO.class);
    setField(servlet, "users", users);
    HttpSession session = mock(HttpSession.class);
    when(session.getAttribute("userId")).thenReturn(42L);
    when(session.getAttribute("role")).thenReturn("USER");
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = response();
    when(request.getSession(false)).thenReturn(session);

    servlet.doGet(request, response);

    verify(response).sendError(HttpServletResponse.SC_FORBIDDEN,
      "Sign in with an admin account to continue");
    verify(users, never()).findById(anyLong());
  }

  @Test
  void adminEndpointInvalidatesSessionWhenDatabaseRoleWasRemoved() throws Exception {
    AdminServlet servlet = new AdminServlet();
    UserDAO users = mock(UserDAO.class);
    setField(servlet, "users", users);
    HttpSession session = mock(HttpSession.class);
    when(session.getAttribute("userId")).thenReturn(42L);
    when(session.getAttribute("role")).thenReturn("ADMIN");
    when(users.findById(anyLong())).thenReturn(Optional.of(
      new User(42L, "Changed Cook", "cook@example.test", Role.USER, "")));
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = response();
    when(request.getSession(false)).thenReturn(session);

    servlet.doGet(request, response);

    verify(session).invalidate();
    verify(response).sendError(HttpServletResponse.SC_FORBIDDEN,
      "Admin access has been removed. Sign in again.");
  }

  private static HttpServletRequest request(String body) throws Exception {
    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getReader()).thenReturn(new BufferedReader(new StringReader(body)));
    return request;
  }

  private static HttpServletResponse response() throws Exception {
    HttpServletResponse response = mock(HttpServletResponse.class);
    when(response.getWriter()).thenReturn(new PrintWriter(new StringWriter()));
    return response;
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = target.getClass().getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }
}
