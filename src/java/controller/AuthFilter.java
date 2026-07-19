/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import java.io.IOException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

/**
 * Chặn truy cập trái phép theo vai trò (role_id):
 * 1 = Admin, 2 = Ban quản lý, 3 = Nhân viên, 4 = Chủ căn hộ, 5 = Đại diện thuê.
 *
 * Chưa đăng nhập -> đá về login.jsp.
 * Đăng nhập sai vai trò (vd: Cư dân gõ URL vào ManageRequestServlet) -> đá về access-denied.jsp.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.substring(contextPath.length());

        // Các đường dẫn công khai, không cần đăng nhập
        if (isPublicPath(path)) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            response.sendRedirect(contextPath + "/login.jsp");
            return;
        }

        // Re-check is_active từ DB: tài khoản có thể đã bị Admin khóa SAU KHI
        // session này được tạo, nên không thể chỉ tin vào roleId lưu sẵn trong session.
        dal.AccountDAO authDao = new dal.AccountDAO();
        if (!authDao.isActive(user.getAccountId())) {
            session.invalidate();
            response.sendRedirect(contextPath + "/login.jsp");
            return;
        }

        int roleId = user.getRoleId();

        if (path.equals("/AdminServlet") && roleId != 1) {
            response.sendRedirect(contextPath + "/access-denied.jsp");
            return;
        }
        if ((path.equals("/ManageApartmentServlet") || path.equals("/ManageRequestServlet"))
                && roleId != 1 && roleId != 2) {
            response.sendRedirect(contextPath + "/access-denied.jsp");
            return;
        }
        if (path.equals("/EmployeeTaskServlet") && roleId != 3) {
            response.sendRedirect(contextPath + "/access-denied.jsp");
            return;
        }
        // Quản lý hóa đơn: CHỈ Admin và Ban quản lý được lập/gửi/xóa hóa đơn thủ công.
        // Nhân viên không có quyền vào module này.
        if (path.equals("/ManageInvoiceServlet") && roleId != 1 && roleId != 2) {
            response.sendRedirect(contextPath + "/access-denied.jsp");
            return;
        }
        // Quản lý cư dân: hồ sơ từng người sống trong căn hộ — chỉ Admin/Ban quản lý.
        if (path.equals("/ManageResidentServlet") && roleId != 1 && roleId != 2) {
            response.sendRedirect(contextPath + "/access-denied.jsp");
            return;
        }
        // Duyệt đăng ký trông xe / chuyển đồ — chỉ Admin/Ban quản lý.
        if (path.equals("/ManageRegistrationServlet") && roleId != 1 && roleId != 2) {
            response.sendRedirect(contextPath + "/access-denied.jsp");
            return;
        }
        // role 4 = Chủ căn hộ, role 5 = Đại diện thuê -- cả 2 đều được vào Dashboard Cư dân
        if (path.equals("/ResidentServlet") && roleId != 4 && roleId != 5) {
            response.sendRedirect(contextPath + "/access-denied.jsp");
            return;
        }
        // Theo dõi tiến độ: Admin/BQL xem toàn bộ căn hộ, Cư dân (4,5) chỉ xem
        // yêu cầu của CHÍNH căn hộ mình (TrackProgressServlet tự lọc theo apartment_id).
        if (path.equals("/TrackProgressServlet")
                && roleId != 1 && roleId != 2 && roleId != 4 && roleId != 5) {
            response.sendRedirect(contextPath + "/access-denied.jsp");
            return;
        }

        chain.doFilter(req, res);
    }

    private boolean isPublicPath(String path) {
        if (path.equals("/") || path.equals("/index.html")
                || path.equals("/login.jsp") || path.equals("/LoginServlet")
                || path.equals("/access-denied.jsp")
                || path.equals("/shared.css")) {
            return true;
        }
        // Cho phép tài nguyên tĩnh (css, js, ảnh, font-icon...) đi qua thoải mái
        return path.endsWith(".css") || path.endsWith(".js")
                || path.endsWith(".png") || path.endsWith(".jpg")
                || path.endsWith(".jpeg") || path.endsWith(".svg")
                || path.endsWith(".woff") || path.endsWith(".woff2");
    }
}
