package edu.javaweb;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

@WebServlet("/message/delete")
public class MessageDeleteServlet extends HttpServlet{
     
          protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException,ServletException {
                   
                request.setCharacterEncoding(StandardCharsets.UTF_8.name());
                response.setContentType("text/html; charset=UTF-8");

               HttpSession session =request.getSession(false);
               String user=(session==null)? null : (String)session.getAttribute("loginUser");
                if(user==null){  response.sendRedirect(request.getContextPath()+"/login.html");   return; }
                 
                 String f_id  = request.getParameter("id");
                 try {
                          int id = Integer.parseInt(f_id);
                          MessageStore.delete(id,user);
                        } catch(NumberFormatException ignore) {}
                            
                            response.sendRedirect(request.getContextPath()+"/message");
                             }
                     }                             











                                                