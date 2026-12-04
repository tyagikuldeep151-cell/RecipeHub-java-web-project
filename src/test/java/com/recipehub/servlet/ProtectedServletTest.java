package com.recipehub.servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProtectedServletTest {
  @Test
  void recipeSubmissionRequiresAnAuthenticatedUser() throws Exception {
    RecipeServlet servlet = new RecipeServlet();
    HttpServletRequest request = request("POST", null, null, null, null);
    HttpServletResponse response = response();

    servlet.doPost(request, response);

    verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
  }

  @Test
  void privateRecipeListRequiresAnAuthenticatedUser() throws Exception {
    RecipeServlet servlet = new RecipeServlet();
    HttpServletRequest request = request("GET", "true", null, null, null);
    HttpServletResponse response = response();

    servlet.doGet(request, response);

    verify(response).sendError(HttpServletResponse.SC_UNAUTHORIZED,
      "Please log in to view your recipes");
  }

  @Test
  void reviewSubmissionRequiresAnAuthenticatedUser() throws Exception {
    ReviewServlet servlet = new ReviewServlet();
    HttpServletRequest request = request("POST", null, "/17", null, null);
    HttpServletResponse response = response();

    servlet.doPost(request, response);

    verify(response).sendError(HttpServletResponse.SC_UNAUTHORIZED,
      "Please log in to leave a review");
  }

  @Test
  void reviewSubmissionRejectsRatingsOutsideTheSupportedRange() throws Exception {
    ReviewServlet servlet = new ReviewServlet();
    HttpSession session = mock(HttpSession.class);
    when(session.getAttribute("userId")).thenReturn(12L);
    HttpServletRequest request = request("POST", null, "/17", session,
      "{\"rating\":6,\"comment\":\"Too many stars\"}");
    HttpServletResponse response = response();

    servlet.doPost(request, response);

    verify(response).setStatus(422);
  }

  @Test
  void reviewDeletionRequiresAnAuthenticatedUser() throws Exception {
    ReviewServlet servlet = new ReviewServlet();
    HttpServletRequest request = request("DELETE", null, "/17", null, null);
    HttpServletResponse response = response();

    servlet.doDelete(request, response);

    verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
  }

  @Test
  void everyAdminMutationRequiresAnAdministratorSession() throws Exception {
    for (String method : new String[] {"POST", "PATCH", "DELETE"}) {
      AdminServlet servlet = new AdminServlet();
      HttpServletRequest request = request(method, null, null, null, null);
      HttpServletResponse response = response();

      servlet.service(request, response);

      verify(response).sendError(HttpServletResponse.SC_FORBIDDEN,
        "Sign in with an admin account to continue");
    }
  }

  private static HttpServletRequest request(
      String method, String mine, String path, HttpSession session, String body) throws Exception {
    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getMethod()).thenReturn(method);
    when(request.getSession(false)).thenReturn(session);
    when(request.getPathInfo()).thenReturn(path);
    when(request.getParameter("mine")).thenReturn(mine);
    if (body != null) {
      when(request.getReader()).thenReturn(new BufferedReader(new StringReader(body)));
    }
    return request;
  }

  private static HttpServletResponse response() throws Exception {
    HttpServletResponse response = mock(HttpServletResponse.class);
    when(response.getWriter()).thenReturn(new PrintWriter(new StringWriter()));
    return response;
  }
}
