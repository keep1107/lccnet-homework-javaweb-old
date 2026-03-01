package edu.javaweb;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.*;
import java.nio.charset.StandardCharsets;


@WebServlet("/changepassword")
public class ChangePasswordServlet extends HttpServlet {
          
           protected void doPost(HttpServletRequest request , HttpServletResponse response) throws IOException , ServletException  {
   
           request.setCharacterEncoding(StandardCharsets.UTF_8.name());
           response.setContentType("text/html;charset=UTF-8");

           var session = request.getSession(false);
           if(session == null || session.getAttribute("loginUser") == null )  {
                     response.sendRedirect("login.html");
                      return;
              }
           String username =(String) session.getAttribute("loginUser");
           User user = UserStore.find(username);
           if(user == null) {
                             response.sendRedirect("login.html");
                             return;
              }
                    
             
           String oldpw    =   param(request , "oldpass");
           String  newpw  =   param(request , "newpass");
           String  confirm =   param(request , "confirm"); 
            
           try(PrintWriter  out = response.getWriter()){
                     if(oldpw.isEmpty()  ||  newpw.isEmpty() ||  confirm.isEmpty()) {
                          out.println("""
                                                     <h2>欄位不能空白</h2>
                                             <a href = "changepassword.html">回到修改密碼</a>
                                                       """);
                                               return;
                      }
                      if( !user.getPassword().equals(oldpw)) {
                            out.println("""
                                                        <h2>與登入密碼不符合</h2>
                                               <a href= "changepassword.html">回到修改密碼</a>
                                                          """);
                                                return;
                      }
                      if(!newpw.equals(confirm)) {
                              out.println("""
                                                           <h2> "新的密碼欄位  與  再次確認密碼欄位  不同<h2>
                                                  <a href= "changepassword.html">回到修改密碼</a>
                                                           """);
                                                 return;
                       }
                       if(newpw.equals(oldpw)) {
                                 out.println("""
                                                               <h2> "新的密碼欄位  與  目前密碼欄位 相同<h2>
                                                     <a href= "changepassword.html">回到修改密碼</a>
                                                              """);
                                                 return;
                         }
                        
                         user.setPassword(newpw);
                         out.println("""
                                                         <!DOCTYPE html>
                                                      <html>
                                                            <head>
                                                                <meta charset="UTF-8">
                                                                 <title>修改密碼成功</title>
                                                             </head>
                                                            <body>
                                                                    <h2>修改密碼成功！！</h2>
                                                                     
                                                             </body>
                                                        </html>
                                                        """ );
                   }
            }


             private static String param(HttpServletRequest req, String name) {
                       String c = req.getParameter(name);
                        return c ==null? "" : c.trim();
                  }
           }