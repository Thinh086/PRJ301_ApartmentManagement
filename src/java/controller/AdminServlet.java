/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dal.AccountDAO;
import dal.ResidentProfileDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Resident;
import model.User;
import util.ValidationUtil;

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

        try {
            if ("add".equals(action)) {
                int roleId = Integer.parseInt(request.getParameter("roleId"));

                if (roleId < 1 || roleId > 5) {
                    request.setAttribute("error", "Vai trò không hợp lệ.");
                } else if (roleId == 4 || roleId == 5) {
                    // Chủ căn hộ / Người thuê: PHẢI cấp dựa trên 1 hồ sơ cư dân có sẵn
                    // (thêm ở "Quản lý cư dân" trước) — không gõ tên tự do nữa, để tài
                    // khoản mới luôn được gán đúng căn hộ mà cư dân đó thuộc về.
                    String residentIdStr = request.getParameter("residentId");
                    String username = request.getParameter("username");
                    String password = request.getParameter("password");
                    String email = request.getParameter("email");
                    String phone = request.getParameter("phone");

                    String err = null;
                    if (residentIdStr == null || residentIdStr.trim().isEmpty()) {
                        err = "Vui lòng chọn 1 cư dân để cấp tài khoản.";
                    }
                    if (err == null) err = ValidationUtil.validateUsername(username);
                    if (err == null) err = ValidationUtil.validatePassword(password, true);
                    if (err == null) err = ValidationUtil.validateEmail(email, false);
                    if (err == null) err = ValidationUtil.validatePhone(phone, false);

                    if (err != null) {
                        request.setAttribute("error", err);
                    } else {
                        int residentId = Integer.parseInt(residentIdStr);
                        ResidentProfileDAO residentDao = new ResidentProfileDAO();
                        String provisionErr = residentDao.provisionAccountForResident(residentId,
                                username.trim(), password, email, phone, roleId);
                        request.setAttribute(provisionErr == null ? "message" : "error",
                                provisionErr == null ? "Đã tạo tài khoản và tự động gán đúng căn hộ của cư dân này!" : provisionErr);
                    }

                } else {
                    // Admin / Ban quản lý / Nhân viên: giữ nguyên luồng cũ, gõ tên trực tiếp
                    // (những vai trò này không gắn với 1 căn hộ cụ thể nào).
                    String username = request.getParameter("username");
                    String password = request.getParameter("password");
                    String fullName = request.getParameter("fullName");
                    String email = request.getParameter("email");
                    String phone = request.getParameter("phone");

                    String err = ValidationUtil.validateUsername(username);
                    if (err == null) err = ValidationUtil.validatePassword(password, true);
                    if (err == null) err = ValidationUtil.validateName(fullName, "Họ tên", 100);
                    if (err == null) err = ValidationUtil.validateEmail(email, false);
                    if (err == null) err = ValidationUtil.validatePhone(phone, false);

                    if (err != null) {
                        request.setAttribute("error", err);
                    } else {
                        User u = new User();
                        u.setUsername(username.trim());
                        u.setPassword(password);
                        u.setFullName(fullName.trim());
                        u.setEmail(email);
                        u.setPhone(phone);
                        u.setRoleId(roleId);

                        boolean ok = dao.insertAccount(u);
                        if (ok) {
                            request.setAttribute("message", "Thêm tài khoản thành công!");
                        } else {
                            request.setAttribute("error", "Thêm tài khoản thất bại (username có thể đã tồn tại).");
                        }
                    }
                }

            } else if ("edit".equals(action)) {
                int newRoleId = Integer.parseInt(request.getParameter("roleId"));
                int accountId = Integer.parseInt(request.getParameter("accountId"));

                if (newRoleId < 1 || newRoleId > 5) {
                    request.setAttribute("error", "Vai trò không hợp lệ.");
                    loadListAndForward(request, response);
                    return;
                }

                String fullName = request.getParameter("fullName");
                String email = request.getParameter("email");
                String phone = request.getParameter("phone");
                String password = request.getParameter("password"); // để trống nếu không đổi mật khẩu

                String err = ValidationUtil.validateName(fullName, "Họ tên", 100);
                if (err == null) err = ValidationUtil.validateEmail(email, false);
                if (err == null) err = ValidationUtil.validatePhone(phone, false);
                if (err == null) err = ValidationUtil.validatePassword(password, false);
                if (err != null) {
                    request.setAttribute("error", err);
                    loadListAndForward(request, response);
                    return;
                }

                // Cùng 1 ràng buộc như khóa/xóa: không cho đổi role của Admin đang hoạt
                // động DUY NHẤT sang vai trò khác — trước đây chỉ chặn ở "toggle"/"delete",
                // "edit" (đổi role) lại bỏ sót, có thể tự khóa toàn hệ thống khỏi Admin.
                User beforeEdit = dao.getAccountById(accountId);
                if (beforeEdit != null && beforeEdit.getRoleId() == 1 && beforeEdit.isActive()
                        && newRoleId != 1 && dao.countActiveAdmins() <= 1) {
                    request.setAttribute("error",
                            "Không thể đổi vai trò: đây là tài khoản Admin duy nhất đang hoạt động trong hệ thống!");
                    loadListAndForward(request, response);
                    return;
                }

                User u = new User();
                u.setAccountId(accountId);
                u.setFullName(fullName.trim());
                u.setEmail(email);
                u.setPhone(phone);
                u.setRoleId(newRoleId);
                u.setPassword(password); // để trống nếu không đổi mật khẩu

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
        } catch (NumberFormatException nfe) {
            request.setAttribute("error", "Dữ liệu nhập không hợp lệ.");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Có lỗi xảy ra trong quá trình xử lý.");
        }

        loadListAndForward(request, response);
    }

    private void loadListAndForward(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AccountDAO dao = new AccountDAO();
        List<User> accountList = dao.getAllAccounts();
        request.setAttribute("accountList", accountList);

        // Danh sách cư dân CHƯA có tài khoản — dùng cho dropdown khi thêm tài
        // khoản vai trò Chủ căn hộ / Người thuê (xem manage-residents.jsp để thêm hồ sơ).
        ResidentProfileDAO residentDao = new ResidentProfileDAO();
        List<Resident> residentsWithoutAccount = residentDao.getResidentsWithoutAccount();
        request.setAttribute("residentsWithoutAccount", residentsWithoutAccount);

        request.getRequestDispatcher("admin-accounts.jsp").forward(request, response);
    }
}
