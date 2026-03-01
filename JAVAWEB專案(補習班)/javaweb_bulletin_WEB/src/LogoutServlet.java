package edu.javaweb;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.*;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session != null) session.invalidate();

         response.sendRedirect(request.getContextPath() + "/login.html");
    }
       protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException,ServletException {
          doPost(request, response);
               }
}