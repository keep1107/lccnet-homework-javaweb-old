package edu.javaweb;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.*;
import java.nio.charset.StandardCharsets;


@WebServlet("/welcome")
public class WelcomeServlet extends HttpServlet {

       protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
                                        
              request.setCharacterEncoding(StandardCharsets.UTF_8.name());      
              response.setContentType("text/html; charset=UTF-8");

              HttpSession session = request.getSession(false);
              String user = (session==null)? null : (String)session.getAttribute("loginUser");
              if(user==null){
                       response.sendRedirect(request.getContextPath()+"/login.html");
                        return;
                 }
              String context = request.getContextPath();
              try(PrintWriter out = response.getWriter()) {

                 out.println("""
                      <!DOCTYPE html>
                       <html>
                          <head>
                              <meta charset="UTF-8">
                               <title>★★★歡迎來到某某同好會☆☆☆</title>
                               <style>
                                     body {
                                         font-family:system-ui;
                                          padding:24px;
                                          background-image : url ('%s/img/bb.jpg');
                                          background-size : cover;
                                          background-repeat : no-repeat;
                                          background-attachment : fixed;
                                          background-position : center;  
                                         }
                                     h1 {
                                          color:#2c3e50;
                                        }
                                </style>
                          </head>
                          <body>
                               <h1>★★★歡迎  %s  來到某某某同好會☆☆☆</h1>
                               <img src="%s/img/card.png" alt="Rabbit" style="width:100%%;max-width:1200px;display:block;margin:auto;">
                           </body>
                        </html>
                        """.formatted(context,user,context));
                 }
         }
  }