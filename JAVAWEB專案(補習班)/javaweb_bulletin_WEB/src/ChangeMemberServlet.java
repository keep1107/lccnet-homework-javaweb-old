package edu.javaweb;
  
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import jakarta.servlet.*;
import java.io.*;
import java.util.regex.Pattern;

@WebServlet("/changemember")
public class ChangeMemberServlet extends HttpServlet {

     private static String esc(String s) {
         if(s==null) {
               return "";
        }
           return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
       }

    private static String sel(String v ,String cur)  {  return (v!=null && v.equals(cur))?"   selected":"";  }    

    private static String chk(String v, String cur)  {  return (v!=null && v.equals(cur))?"   checked":"";  }

protected void doGet(HttpServletRequest request , HttpServletResponse response) throws IOException, ServletException {

response.setContentType("text/html;charset=UTF-8" );
//可能session還在，但使用都己登出
HttpSession  session= request.getSession(false);
if(session==null || session.getAttribute("loginUser")==null) {
    response.sendRedirect("login.html");
    return;
}
String username = (String) session.getAttribute("loginUser");
User user =UserStore.find(username);
if(user==null) {
      response.sendRedirect("login.html");
     return;
}

try(PrintWriter out = response.getWriter()) {
        out.println("""
          <!DOCTYPE html>
             <html lang="zh-Hant">
                <head>
                   <meta charset="UTF-8" >
                    <title>修改會員資料</title>
                    <style>
                       body { 
                                   font-family:system-ui , Segoe UI , Arial;
                                     padding:24px
                                     }
                       label { 
                                    display:block;
                                     margin:10px  0  6px
                                     }
                       input , select { 
                                                  padding: 8px;
                                                  width: 320px;
                                                  max-width:90%
                                      }
                        .row {
                                  margin:10px 0
                                      }
                        .hint{ 
                                   font-size : 12px; color : #FF3333 
                                      }
                        .btn { 
                                   margin-top: 12px ; padding : 8px 14px 
                                      }  
                     </style>
                 </head>
                 <body>
                    <h1>修改會員資料</h1>
             """);

         out.println("<form  action='changemember' method='POST' >") ;
          
           out.printf("<div class='row'><label>帳號</label>"
                              +"<input type='text' name='username' value='%s' readonly></div>" ,esc(user.getUsername()));

            out.printf("<div class='row'><label>姓名</label>"
                             +"<input type='text' name='yourname' value='%s' required></div>",esc(user.getYourname()));


             out.printf("<div class='row'><label>性別</label>"
                             +"<label><input type='radio' name='gender' value='男'"+chk("男" ,user.getGender())+">男 </label>"  
                             +"<label><input type='radio' name='gender' value='女'"+chk("女" ,user.getGender())+">女</label>"
                             + "</div>");

    
          out.printf("<div class='row'><label>出生國家</label>"
                               +"<select name='country' required>"
                               +"<option value='英國'"+sel("英國",user.getCountry())+">英國</option>"
                               +"<option value='美國'"+sel("美國",user.getCountry())+">美國</option>"
                               +"<option value='日本'"+sel("日本",user.getCountry())+">日本</option>"
                               +"<option value='中國'"+sel("中國",user.getCountry())+">中國</option>"
                               +"<option value='台灣'"+sel("台灣",user.getCountry())+">台灣</option>"
                               +"<option value='韓國'"+sel("韓國",user.getCountry())+">韓國</option>"
                               +"</select></div>");


           out.printf("<div class='row'><label>生日</label>"
                             +"<input type='date' name='birthday' value='%s' required></div>",esc(user.getBirthday()));


           out.printf("<div class='row'><label>手機</label>"
                             +"<input type='tel' name='phone' value='%s' required pattern='^[0-9]{10}$'  placeholder='EX: 09728881168'>"
                             +"<div class='hint'>僅能數字，只允許輸入台灣手機(+886)10碼</div></div>",esc(user.getPhone()));



          out.printf("<div class='row'><label>Email</label>"
                        + "<input type='email' name='email' value='%s' required  pattern='[A-Za-z0-9._%%+-]+@gmail\\.com'  placeholder='EX:  lccent@gmail.com'>"
                            + "<div>只允許使用Gmail信箱，非Gmail是無法收到訊息</div></div>", esc(user.getEmail()));


           out.println("<button class='btn' type='submit'>確認送出</button> ");

             //const是不可被改變，不可重複宣告
               out.println("""
                <script>
                  const form=document.querySelector("form");

                  form.addEventListener("submit", e=>{

                    const email=form.email.value.trim();

                    const re=/^[A-Za-z0-9._%+-]+@gmail\\.com$/;

                    if(!re.test(email)){
                      e.preventDefault();
                      alert("Email 格式不正確");
                    }
                  });
                </script>
                </body></html>
            """);
     }
}

protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {

req.setCharacterEncoding("UTF-8");
res.setContentType("text/html;charset=UTF-8");
 
HttpSession session_1 =req.getSession(false);
if(session_1 == null || session_1.getAttribute("loginUser") == null)
  {
   res.sendRedirect("login.html");
   return;
   }

String username = (String) session_1.getAttribute("loginUser");
User user = UserStore.find(username);
       if(user==null){
              res.sendRedirect("login.html");
              return;
           }

String yourname = req.getParameter("yourname");

String gender      = req.getParameter("gender");

String  country    =  req.getParameter("country");

String  birthday   = req.getParameter("birthday");

String  phone       = req.getParameter("phone");

String  email         = req.getParameter("email");

boolean info =false;
  if(yourname==null || yourname.isBlank())  {info=true;}

   if(gender==null || gender.isBlank())  {info=true;}

   if(country==null || country.isBlank())  {info=true;}

   if(birthday==null || birthday.isBlank())  {info=true;}  //用選的會出現

   if(phone==null || !Pattern.matches("^[0-9]{10}$",phone))  {info=true;}

   if(email==null || !Pattern.matches("^[A-Za-z0-9._%+-]+@gmail\\.com$",email))  {info=true;}

   String ctx = req.getContextPath();  // 取得應用程式路徑

  if(info)  {
      try(PrintWriter out = res.getWriter())   {
                out.println("""
                           <!DOCTYPE html>
                         <html>
                               <head>
                                       <meta charset="UTF-8">
                                        <title>修改失敗</title>
                               </head>
                                <body>
                             <h2>欄位空白或格式不正確，請再次確認</h2>""");
           out.println("<img src='"+ctx +"/img/images.jpg'  alt='哭哭臉'  width='120'>");
            out.println("<p><a href='changemember'>回修改會員資料</a></p>");
           out.println("</body></html>");        
                    }
                    return;
           } 
         user.setYourname(yourname);
         user.setGender(gender);
         user.setCountry(country);
         user.setBirthday(birthday);
         user.setPhone(phone);
         user.setEmail(email);

         UserStore.save(user);

         try(PrintWriter out = res.getWriter()) {
                out.println("""
                    <!DOCTYPE html>
                  <html lang="zh-Hant">
                       <head>
                           <meta charset="UTF-8">
                            <title>修改成功</title>
                          <style>
                              body {
                                     font-family:system-ui, Arial;
                                      padding:24px;
                                         }
                                 input[readonly],select[disabled] {
                                              background-color:#f2f2f2;
                                                        border:1px solid:#ccc;
                                                        color:#333;
                                                        padding:6px; 
                                                        width:250px;
                                                     }
                                           .row {  
                                                    margin-bottom: 10px; 
                                                       }       
                                             .success {
                                                           color:green;
                                                            font-weight:bold; 
                                                            margin-bottom:16px;
                                                          }
                                          </style>
                                         </head>
                                     <body>
                                            <h2 class="success">修改會員資料成功！！！</h2>
                                        """);
  User user10 =UserStore.find(username);
                                       
 out.printf("""
 <div class='row'><label>帳號：</label><input type='text' value='%s' readonly></div>
 <div class='row'><label>姓名：</label><input type='text' value='%s' readonly></div>
 <div class='row'><label>性別：</label><input type='text' value='%s' readonly></div>
 <div class='row'><label>國家：</label><input type='text' value='%s' readonly></div>
 <div class='row'><label>生日：</label><input type='text' value='%s' readonly></div>
<div class='row'><label>電話：</label><input type='text' value='%s' readonly></div>
<div class='row'><label>email：</label><input type='text' value='%s' readonly></div>
 <br><br>
     </body>
   </html>
""",                                                    
esc(user10.getUsername()),
esc(user10.getYourname()),
esc(user10.getGender()),
esc(user10.getCountry()),
esc(user10.getBirthday()),
esc(user10.getPhone()),
esc(user10.getEmail())
);
       }
  }
}
 