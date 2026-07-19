/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dal.AccountDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Nếu đã đăng nhập rồi thì khỏi vào lại trang login, thẳng ra Tổng quan luôn
        // NHƯNG phải kiểm tra lại is_active trong DB, vì tài khoản có thể đã bị Admin
        // khóa SAU KHI session này được tạo (session cũ không tự biết điều đó).
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User sessionUser = (User) session.getAttribute("user");
            AccountDAO dao = new AccountDAO();
            if (dao.isActive(sessionUser.getAccountId())) {
                response.sendRedirect("index.html");
                return;
            } else {
                // Tài khoản đã bị khóa giữa chừng -> hủy session, bắt đăng nhập lại
                session.invalidate();
                request.setAttribute("error", "Tài khoản của bạn đã bị khóa, vui lòng liên hệ Admin.");
            }
        }
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Chặn sớm nếu để trống, tránh query DB không cần thiết và cho thông báo rõ hơn
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        AccountDAO dao = new AccountDAO();
        User user = dao.checkLogin(username.trim(), password);

        if (user == null) {
            request.setAttribute("error", "Sai tên đăng nhập hoặc mật khẩu, hoặc tài khoản đã bị khóa!");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        // Lưu thông tin tài khoản vào Session sau khi đăng nhập thành công
        HttpSession session = request.getSession();
        session.setAttribute("user", user);
        response.sendRedirect("index.html");
    }
}