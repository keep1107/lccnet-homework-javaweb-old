package edu.javaweb;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/html; charset=UTF-8");

        String username = param(request, "username");
        String password = param(request, "password");

        try (PrintWriter out = response.getWriter()) {
            if (UserStore.validate(username, password)) {
                // 登入成功 → 建立 Session
                HttpSession session = request.getSession(true);
                session.setAttribute("loginUser", username);

                // 顯示歡迎頁
                response.sendRedirect("homepage.html");
            } else {
                out.println("<h3>帳號或密碼錯誤</h3>");
                out.println("<a href='login.html'>回登入</a>");
            }
        }
    }

    private static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    // 簡單避免 XSS
    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
