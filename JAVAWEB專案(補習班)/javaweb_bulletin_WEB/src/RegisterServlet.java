package edu.javaweb;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/html; charset=UTF-8");

        String username = trim(request.getParameter("username"));
        String  yourname  = trim(request.getParameter("yourname"));
        String gender =  trim(request.getParameter("gender"));
        String password = trim(request.getParameter("password"));
        String country  = trim(request.getParameter("country"));
        String birthday = trim(request.getParameter("birthday"));
        String phone    = trim(request.getParameter("phone"));
        String email    = trim(request.getParameter("email"));
        

        try (PrintWriter out = response.getWriter()) {
            // 簡單驗證
            if (isEmpty(username) || isEmpty(password) || isEmpty(country)
                    || isEmpty(birthday) || isEmpty(phone) || isEmpty(email)   
                    || isEmpty(gender) ||  isEmpty(yourname)) {
                out.println("<h3>欄位不可空白</h3>");
                out.println("<a href='register.html'>回註冊</a>");
                return;
            }
            // 帳號不能重複
            if (UserStore.exists(username)) {
                out.println("<h3>此帳號已被註冊</h3>");
                out.println("<a href='register.html'>回註冊</a>");
                return;
            }

            User user = new User(username, yourname , gender, password, country, birthday, phone, email);
            UserStore.save(user);

            out.println("<h3>註冊成功！</h3>");
            out.println("<a href='login.html'>前往登入</a>");
        }
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }
    private static boolean isEmpty(String s) { return s == null || s.isEmpty(); }
}
