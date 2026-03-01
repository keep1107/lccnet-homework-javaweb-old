package edu.javaweb;

import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import jakarta.servlet.*;
import java.io.*;

@WebServlet("/master_logout")
public class MasterLogoutServlet extends HttpServlet {

   
    private void logoutMaster(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {
            // 只移除版主身分，不影響一般會員登入狀態
            session.removeAttribute("isMaster");
        }

        // 回到版主登入頁（注意加上 contextPath）
        response.sendRedirect(request.getContextPath() + "/master.html");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        logoutMaster(request, response);  
    }
}
