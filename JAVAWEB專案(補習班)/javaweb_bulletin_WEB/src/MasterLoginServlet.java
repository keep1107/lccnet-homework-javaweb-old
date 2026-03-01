package edu.javaweb;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;

@WebServlet("/master_login")
 public class MasterLoginServlet extends HttpServlet {
 
     private static final String MASTER_USER = "masterweb";
     private static final String MASTER_PASS =  "master2025web";

protected void doPost (HttpServletRequest request,HttpServletResponse response) throws IOException,ServletException {
  
      response.setCharacterEncoding(StandardCharsets.UTF_8.name());
      String user = request.getParameter("masterUser");
      String pass = request.getParameter("masterPass");
      
       if( MASTER_USER.equals(user)  &&  MASTER_PASS.equals(pass) ) {
           HttpSession session = request.getSession(true);
           session.setAttribute("isMaster", Boolean.TRUE) ;
              response.sendRedirect("bulletin");
              }else{
                   response.sendRedirect("master.html");
                   }
           }
}

