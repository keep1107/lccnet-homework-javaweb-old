package edu.javaweb;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.net.URLEncoder;
import java.time.*;
import java.time.format.DateTimeFormatter;

@WebServlet("/bulletin")
public class BulletinServlet extends HttpServlet {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int PAGE_SIZE = 25;

    @Override
    public void init() throws ServletException {
        BulletinStore.initDemoIfEmpty();
    }

    // 判斷是否為版主
    private boolean isMaster(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object flag = (session == null) ? null : session.getAttribute("isMaster");
        return Boolean.TRUE.equals(flag);
    }

    // HTML 轉義
    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private static String context(HttpServletRequest request) {
        return request.getContextPath();
    }

    // ===================== GET =====================

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/html; charset=UTF-8");

        String action = request.getParameter("action"); // 版主行為 new/edit/view/list
        String ids    = request.getParameter("id");     // 會員/版主點進去的公告 id

        // 沒有 action、也沒有 id → 一般列表（可搜尋、可分頁）
        if (action == null && ids == null) {
            renderList(request, response);
            return;
        }

        // 只有 id 沒有 action → 內文頁
        if (ids != null && action == null) {
            try {
                renderView(request, response, Integer.parseInt(ids));
            } catch (NumberFormatException e) {
                response.sendRedirect(context(request) + "/bulletin");
            }
            return;
        }

        // 其他有 action 的情況
        switch (action) {
            case "list": { // 一樣走列表（保留舊習慣）
                renderList(request, response);
                return;
            }
            case "view": { // view + id
                try {
                    renderView(request, response, Integer.parseInt(ids));
                } catch (NumberFormatException e) {
                    response.sendRedirect(context(request) + "/bulletin");
                }
                return;
            }
            case "new": { // 新增表單（限版主）
                if (!isMaster(request)) {
                    response.sendRedirect(context(request) + "/bulletin");
                    return;
                }
                renderForm(response, null, null);
                return;
            }
            case "edit": { // 編輯表單（限版主）
                if (!isMaster(request)) {
                    response.sendRedirect(context(request) + "/bulletin");
                    return;
                }
                try {
                    Bulletin b = BulletinStore.find(Integer.parseInt(ids));
                    if (b == null) {
                        response.sendRedirect(context(request) + "/bulletin");
                        return;
                    }
                    renderForm(response, b, null);
                } catch (NumberFormatException e) {
                    response.sendRedirect(context(request) + "/bulletin");
                }
                return;
            }
            default: {
                response.sendRedirect(context(request) + "/bulletin");
            }
        }
    }

    // ===================== POST =====================

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {

        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/html; charset=UTF-8");

        String action = request.getParameter("action");
        if (action == null) {
            response.sendRedirect(context(request) + "/bulletin");
            return;
        }

        // 所有新/改/刪 都必須是版主
        if (!isMaster(request)) {
            response.sendRedirect(context(request) + "/bulletin");
            return;
        }

        switch (action) {
            case "create": {
                String category = request.getParameter("category");
                String subject  = request.getParameter("subject");
                String content  = request.getParameter("content");

                if (blank(category) || blank(subject) || blank(content)) {
                    renderForm(response, null, "類別 / 主旨 / 內容 不可以是空白！！！");
                    return;
                }

                BulletinStore.add(category, subject, content);
                response.sendRedirect(context(request) + "/bulletin");
                return;
            }
            case "update": {
                String ids      = request.getParameter("id");
                String category = request.getParameter("category");
                String subject  = request.getParameter("subject");
                String content  = request.getParameter("content");

                int id;
                try {
                    id = Integer.parseInt(ids);
                } catch (NumberFormatException e) {
                    response.sendRedirect(context(request) + "/bulletin");
                    return;
                }

                if (blank(category) || blank(subject) || blank(content)) {
                    Bulletin b = BulletinStore.find(id);
                    renderForm(response, b, "類別 / 主旨 / 內容 不可以是空白！！！");
                    return;
                }

                BulletinStore.update(id, category, subject, content);
                response.sendRedirect(context(request) + "/bulletin?action=view&id=" + id);
                return;
            }
            case "delete": {
                String ids = request.getParameter("id");
                try {
                    int id = Integer.parseInt(ids);
                    BulletinStore.delete(id);
                } catch (NumberFormatException ignore) {
                }
                response.sendRedirect(context(request) + "/bulletin");
                return;
            }
            default: {
                response.sendRedirect(context(request) + "/bulletin");
            }
        }
    }

    // ===================== 列表（含搜尋 + 分頁） =====================

    private void renderList(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        // 頁碼
        int page = 1;
        try {
            page = Math.max(1, Integer.parseInt(request.getParameter("page")));
        } catch (Exception ignore) {
        }

        // 搜尋關鍵字
        String keyword = request.getParameter("keyword");
        if (keyword != null) keyword = keyword.trim();
        if (keyword != null && keyword.isEmpty()) keyword = null;

        // 取得所有符合關鍵字的結果（已經是「最新在前」）
        List<Bulletin> all = BulletinStore.searchAll(keyword);
        int total = all.size();

        int totalPages = total == 0 ? 1 : (int) Math.ceil(total / (double) PAGE_SIZE);
        if (page > totalPages) page = totalPages;

        List<Bulletin> list;
        if (total == 0) {
            list = Collections.emptyList();
        } else {
            int from = (page - 1) * PAGE_SIZE;
            if (from < 0) from = 0;
            if (from >= total) from = 0;
            int to = Math.min(from + PAGE_SIZE, total);
            list = new ArrayList<>(all.subList(from, to));
        }

        boolean master = isMaster(request);
        String ctx = context(request);

        // 分頁時要保留搜尋關鍵字
        String queryForPage = "";
        String keywordValue = "";
        if (keyword != null) {
            keywordValue = keyword;
            try {
                queryForPage = "&keyword=" + URLEncoder.encode(keyword, StandardCharsets.UTF_8.name());
            } catch (Exception e) {
                // 理論上不會錯，錯了就當不帶 keyword
                queryForPage = "";
            }
        }

        try (PrintWriter out = response.getWriter()) {
            out.println("""
                <!DOCTYPE html>
                <html lang="zh-Hant">
                <head>
                  <meta charset="UTF-8">
                  <title>佈告欄</title>
                  <style>
                    body {
                      font-family: system-ui;
                      padding: 20px;
                    }
                    h1 {
                      margin-bottom: 10px;
                    }
                    .search-box {
                      margin-bottom: 12px;
                    }
                    .search-box input[type="text"] {
                      padding: 4px 8px;
                      width: 220px;
                    }
                    .search-box button {
                      padding: 4px 8px;
                      cursor: pointer;
                    }
                    .row {
                      margin: 8px 0;
                    }
                    .new {
                      display: inline-block;
                      margin-left: 6px;
                      font-size: 12px;
                      color: #d00;
                      border: 1px solid #d00;
                      padding: 0 4px;
                      border-radius: 4px;
                    }
                    .pager a, .pager span {
                      margin: 0 4px;
                    }
                    .actions {
                      margin-bottom: 12px;
                    }
                    .cat {
                      color: #555;
                      margin-left: 6px;
                    }
                    .subject {
                      margin-left: 6px;
                    }
                    a {
                      text-decoration: none;
                    }
                  </style>
                </head>
                <body>
                """);

            out.println("<h1>佈告欄</h1>");

            // 搜尋表單
            out.println("<div class='search-box'>");
            out.println("<form method='get' action='" + ctx + "/bulletin'>");
            out.println("<input type='text' name='keyword' placeholder='輸入關鍵字搜尋' value='" + esc(keywordValue) + "'>");
            out.println("<button type='submit'>搜尋</button>");
            out.println("</form>");
            out.println("</div>");

            if (master) {
                out.println("<div class='actions'><a href='" + ctx + "/bulletin?action=new'>+ 新增公告</a></div>");
            }

            if (list.isEmpty()) {
                if (keyword != null) {
                    out.println("<p>找不到符合「" + esc(keyword) + "」的公告。</p>");
                } else {
                    out.println("<p>目前沒有公告。</p>");
                }
            } else {
                for (Bulletin b : list) {
                    out.println("<div class='row'>"
                            + "<span>" + esc(b.getTodaytime().format(DT)) + "</span>"
                            + "<span class='cat'>[" + esc(b.getCategory()) + "]</span>"
                            + "<span class='subject'><a href='" + ctx + "/bulletin?action=view&id=" + b.getId() + "'>"
                            + esc(b.getSubject()) + "</a></span>"
                            + (BulletinStore.isNew(b.getTodaytime()) ? "<span class='new'>NEW</span>" : "")
                            + "</div>");
                }
            }

            // 分頁列
            if (total > 0) {
                out.println("<div class='pager'>");

                if (page > 1) {
                    out.println("<a href='" + ctx + "/bulletin?page=" + (page - 1) + queryForPage + "'>上一頁</a>");
                } else {
                    out.println("<span>上一頁</span>");
                }

                out.println("<span>第 " + page + " / " + totalPages + " 頁</span>");

                if (page < totalPages) {
                    out.println("<a href='" + ctx + "/bulletin?page=" + (page + 1) + queryForPage + "'>下一頁</a>");
                } else {
                    out.println("<span>下一頁</span>");
                }

                out.println("</div>");
            }

            out.println("</body></html>");
        }
    }

    // ===================== 內文 =====================

    private void renderView(HttpServletRequest request, HttpServletResponse response, int id)
            throws IOException {

        Bulletin b = BulletinStore.find(id);
        if (b == null) {
            response.sendRedirect(context(request) + "/bulletin");
            return;
        }

        boolean master = isMaster(request);
        String ctx = context(request);

        try (PrintWriter out = response.getWriter()) {
            out.println("""
                <!DOCTYPE html>
                <html lang="zh-Hant">
                <head>
                  <meta charset="UTF-8">
                  <title>公告內文</title>
                  <style>
                    body {
                      font-family: system-ui;
                      padding: 20px;
                    }
                    .meta {
                      color: #555;
                      margin-bottom: 10px;
                    }
                    pre {
                      white-space: pre-wrap;
                      font-family: inherit;
                    }
                    .ops a, .ops form {
                      margin-right: 8px;
                      display: inline-block;
                    }
                    .ops button {
                      cursor: pointer;
                    }
                  </style>
                </head>
                <body>
                """);

            out.println("<h1>" + esc(b.getSubject()) + "</h1>");
            out.println("<div class='meta'>"
                    + esc(b.getTodaytime().format(DT))
                    + "　[" + esc(b.getCategory()) + "]"
                    + "</div>");

            out.println("<pre>" + esc(b.getContent()) + "</pre>");

            out.println("<div class='ops'>");
            out.println("<a href='" + ctx + "/bulletin'>回列表</a>");
            if (master) {
                out.println("<a href='" + ctx + "/bulletin?action=edit&id=" + b.getId() + "'>編輯</a>");
                out.println("<form method='post' action='" + ctx + "/bulletin' style='display:inline'>"
                        + "<input type='hidden' name='action' value='delete'>"
                        + "<input type='hidden' name='id' value='" + b.getId() + "'>"
                        + "<button type='submit' onclick='return confirm(\"確定要刪除嗎？\");'>刪除</button>"
                        + "</form>");
            }
            out.println("</div>");

            out.println("</body></html>");
        }
    }

    // ===================== 新增/編輯表單 =====================

    private void renderForm(HttpServletResponse response, Bulletin b, String error)
            throws IOException {

        boolean isUpdate = (b != null);
        String title     = isUpdate ? "編輯公告" : "新增公告";
        String category  = isUpdate ? b.getCategory() : "其他";
        String subject   = isUpdate ? b.getSubject()  : "";
        String content   = isUpdate ? b.getContent()  : "";

        try (PrintWriter out = response.getWriter()) {
            out.println("""
                <!DOCTYPE html>
                <html lang="zh-Hant">
                <head>
                  <meta charset="UTF-8">
                  <title>""");
            out.println(esc(title));
            out.println("""
                  </title>
                  <style>
                    body {
                      font-family: system-ui;
                      padding: 20px;
                    }
                    form {
                      max-width: 600px;
                    }
                    label {
                      display: block;
                      margin-top: 8px;
                    }
                    input[type="text"], textarea, select {
                      width: 100%;
                      padding: 6px;
                      box-sizing: border-box;
                    }
                    textarea {
                      height: 160px;
                    }
                    .error {
                      margin-top: 8px;
                      color: #d00;
                    }
                    .btns {
                      margin-top: 12px;
                    }
                    button {
                      cursor: pointer;
                    }
                  </style>
                </head>
                <body>
                """);

            out.println("<h1>" + esc(title) + "</h1>");
            if (error != null) {
                out.println("<div class='error'>" + esc(error) + "</div>");
            }

            out.println("<form method='post' action='bulletin'>");
            out.println("<input type='hidden' name='action' value='" + (isUpdate ? "update" : "create") + "'>");

            if (isUpdate) {
                out.println("<input type='hidden' name='id' value='" + b.getId() + "'>");
            }

            out.println("<label>類別</label>");
            out.println("<select name='category'>");
            printOpt(out, "系統", category);
            printOpt(out, "活動", category);
            printOpt(out, "維護", category);
            printOpt(out, "公告", category);
            printOpt(out, "其他", category);
            out.println("</select>");

            out.println("<label>主旨</label>");
            out.println("<input type='text' name='subject' value='" + esc(subject) + "'>");

            out.println("<label>內容</label>");
            out.println("<textarea name='content'>" + esc(content) + "</textarea>");

            out.println("<div class='btns'>");
            out.println("<button type='submit'>送出</button>");
            out.println("</div>");

            out.println("</form></body></html>");
        }
    }

    private static void printOpt(PrintWriter out, String v, String selected) {
        out.println("<option value='" + esc(v) + "'" +
                (v.equals(selected) ? " selected" : "") +
                ">" + esc(v) + "</option>");
    }
}
