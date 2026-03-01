package edu.javaweb;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

@WebServlet("/message")
 public class MessageServlet extends HttpServlet {
      private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException,ServletException {

               request.setCharacterEncoding(StandardCharsets.UTF_8.name());
               response.setContentType("text/html;charset=UTF-8");
               
                var session =request.getSession(false);
                 String user =(session==null)?null:(String)session.getAttribute("loginUser");
                 if(user==null){
                        response.sendRedirect("login.html");
                         return;
                    }
                    
       try(PrintWriter out =response.getWriter()) {
               out.println("""
                    <!DOCTYPE html>
                          <html lang="zh-Hant">
                                 <head>
                                        <meta charset="UTF-8">
                                          <title>○○○同好留言版</title>
                                    <style>
                                          body {
                                               font-family:system-ui,Segoe UI,Arial;
                                                padding:20px;
                                                 max-width:860px;
                                                  margin:auto;
                                                    }
                                                  h1 {
                                                      margin-bottom:6px;
                                                      }    
                                                      form textarea {
                                                            width:100%;
                                                             height:90px;
                                                             padding:8px;
                                                        }
                                                       form .row {
                                                             margin:8px 0;
                                                        }
                                                      .btn {
                                                                padding:8px 14px;
                                                                margin-top:8px;
                                                        }
                                                                  .msg {
                                                                                border:1px solid #ddd;
                                                                                 border-radius:8px;
                                                                                 padding:12px;
                                                                                 margin:10px 0;
                                                                      }
                                                                    .meta {
                                                                                  font-size:12px;
                                                                                   color:#666;
                                                                                   margin-bottom:6px;
                                                                       }
                                                                    .content {
                                                                           white-space:pre-wrap;
                                                                            word-break:break-word;
                                                                       }
                                                                      .nav a {
                                                                           margin-right:10px;
                                                                        }
                                                                       .rrd{
                                                                            color:#ff0000; 
                                                                             font-weight:bold;
                                                                          }
                                              </style>
                                        </head>
                                <body>       
                         """);
                      out.println("<h1>歡迎"+esc(user)+"○○同好留言區</h1><br><br>");
                      
                      out.println("""
                                <h2>留言輸入</h2><br>
                                  <p class="rrd">🚫不雅言語或其他人身攻擊言語</p>
                                  <form action="message" method="POST" accept-charset="UTF-8">
                                     <div class="row"><textarea  id=content  name="content" required placeholder="可以提問/提供消息/分享/……等等"></textarea></div>                                 
                                        <p id=domn style="color:red; font-weight:bold;"></p>
                                     
                                          <button class="btn" type="submit">確認送出</button>
                                           </form><br>
                                           <hr>
                                            <h2>其他會員的留言</h2>
                                         """);
                                       
                                      for(Message m:MessageStore.all()) {
                                            out.println("<div class='msg'>");
                                            out.println("<div class='meta'>由 "+ esc(m.getAuthor()) +" 於 " + DT.format(m.getDaytime()) + " 發表</div>");
                                            out.println("<div class='content'>"+esc(m.getContent())+ "</div>");
                                            
                                            
                                           
                                            if(m.getAuthor().equals(user)) {
                                                  out.println("<form action='message/delete' method='POST' style='margin-top:8px'>");
                                                          out.println("<input type='hidden' name='id'  value='"+m.getId()+"'>");
                                                          out.println("<button class='btn' type='submit' onclick='return confirm(\"確定刪除留言？\")'>刪除</button>");
                                                          out.println("</form>");
                                                       }
                                                  out.println("</div>");
                                             }
                             out.println("""
                                 <script>
                                       const  te = document.getElementById("content");
                                       const  bad =document.getElementById("domn");
                                       const  ban =["幹","機掰","你娘","你屌","狗娘養的"];
                                         
                                        te.addEventListener("input",()=>{
                                               const text =te.value;
                                                let found = ban.find(word =>text.includes(word));
                                                  if(found) {
                                                         bad.textContent =  `🚫 禁止輸入「${found}」等不當字詞！`;
                                                          te.value = text.replaceAll(found," * ");
                                                            }else{
                                                              bad.textContent ="";
                                                                 }
                                                                       } );
                                            </script>
                                    </body></html>
                                                  """);
            }
     }
     protected void doPost(HttpServletRequest req, HttpServletResponse rsp) throws IOException,ServletException {
                
              req.setCharacterEncoding(StandardCharsets.UTF_8.name() );

              rsp.setContentType("text/html; charset=UTF-8");
            
              var session=req.getSession(false);
              String user = (session==null)? null : (String) session.getAttribute("loginUser");
              if(user==null) { 
                   rsp.sendRedirect("login.html");
                   return;
                 }
                
                String content =trim(req.getParameter("content"));
                if(!content.isEmpty()){
                      MessageStore.add(user,content);
                  }
                    
                   rsp.sendRedirect("message");

              }
      
private static String trim(String s) {   return s==null?"":s.trim();  }
private static String esc(String s)  {
       if( s==null ) { 
          return "";
          }
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
     }
}


                                       

                                             










