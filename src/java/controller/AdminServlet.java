/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dal.AccountDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;

public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        loadListAndForward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        AccountDAO dao = new AccountDAO();

        if ("add".equals(action)) {
            User u = new User();
            u.setUsername(request.getParameter("username"));
            u.setPassword(request.getParameter("password"));
            u.setFullName(request.getParameter("fullName"));
            u.setEmail(request.getParameter("email"));
            u.setPhone(request.getParameter("phone"));
            u.setRoleId(Integer.parseInt(request.getParameter("roleId")));

            boolean ok = dao.insertAccount(u);
            if (ok) {
                request.setAttribute("message", "Thêm tài khoản thành công!");
            } else {
                request.setAttribute("error", "Thêm tài khoản thất bại (username có thể đã tồn tại).");
            }

        } else if ("edit".equals(action)) {
            User u = new User();
            u.setAccountId(Integer.parseInt(request.getParameter("accountId")));
            u.setFullName(request.getParameter("fullName"));
            u.setEmail(request.getParameter("email"));
            u.setPhone(request.getParameter("phone"));
            u.setRoleId(Integer.parseInt(request.getParameter("roleId")));
            u.setPassword(request.getParameter("password")); // để trống nếu không đổi mật khẩu

            boolean ok = dao.updateAccount(u);
            request.setAttribute(ok ? "message" : "error",
                    ok ? "Cập nhật tài khoản thành công!" : "Cập nhật thất bại!");

        } else if ("toggle".equals(action)) {
            int id = Integer.parseInt(request.getParameter("accountId"));
            boolean active = "1".equals(request.getParameter("active"));

            User target = dao.getAccountById(id);
            // Nếu đang thực hiện KHÓA (active=false) một tài khoản Admin (role_id = 1):
            // không cho phép khóa nếu đây là Admin đang hoạt động duy nhất trong hệ thống
            // (kể cả tự khóa chính mình). Từ 2 Admin đang hoạt động trở lên thì được phép
            // khóa tài khoản Admin khác (vẫn còn ít nhất 1 Admin hoạt động sau khi khóa).
            if (target != null && target.getRoleId() == 1 && !active) {
                int activeAdminCount = dao.countActiveAdmins();
                if (activeAdminCount <= 1) {
                    request.setAttribute("error",
                            "Không thể khóa: đây là tài khoản Admin duy nhất đang hoạt động trong hệ thống!");
                    loadListAndForward(request, response);
                    return;
                }
            }

            dao.toggleActive(id, active);
            request.setAttribute("message", active ? "Đã mở khóa tài khoản." : "Đã khóa tài khoản.");

        } else if ("delete".equals(action)) {
            int id = Integer.parseInt(request.getParameter("accountId"));
            User target = dao.getAccountById(id);
            if (target != null && target.getRoleId() == 1 && target.isActive() && dao.countActiveAdmins() <= 1) {
                request.setAttribute("error",
                        "Không thể xóa: đây là tài khoản Admin duy nhất đang hoạt động trong hệ thống!");
                loadListAndForward(request, response);
                return;
            }
            boolean ok = dao.deleteAccount(id);
            request.setAttribute(ok ? "message" : "error",
                    ok ? "Đã xóa tài khoản!" : "Không thể xóa (tài khoản đang có dữ liệu liên quan, hãy Khóa thay vì Xóa).");
        }

        loadListAndForward(request, response);
    }

    private void loadListAndForward(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AccountDAO dao = new AccountDAO();
        List<User> accountList = dao.getAllAccounts();
        request.setAttribute("accountList", accountList);
        request.getRequestDispatcher("admin-accounts.jsp").forward(request, response);
    }
}
