package controller;

import dal.EmployeeDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Request;
import model.User;
import util.ValidationUtil;

public class EmployeeTaskServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        // AuthFilter đã đảm bảo chỉ tài khoản role_id = 3 (Nhân viên) đã đăng nhập mới vào được đây
        User employee = (User) session.getAttribute("user");

        EmployeeDAO dao = new EmployeeDAO();
        List<Request> taskList = dao.getTasksByEmployee(employee.getAccountId());
        // MỚI: danh sách việc đã duyệt nhưng chưa ai nhận -- để nhân viên chủ động chọn
        List<Request> unassignedList = dao.getUnassignedTasks();

        request.setAttribute("taskList", taskList);
        request.setAttribute("unassignedList", unassignedList);
        request.getRequestDispatcher("manage-employee-tasks.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        User employee = (User) session.getAttribute("user");

        String action = request.getParameter("action");
        EmployeeDAO dao = new EmployeeDAO();

        if ("claim".equals(action)) {
            // MỚI: xử lý khi nhân viên bấm "Nhận việc" ở khu vực Việc đang chờ nhận
            String requestIdStr = request.getParameter("requestId");
            if (requestIdStr != null) {
                try {
                    int requestId = Integer.parseInt(requestIdStr);
                    boolean success = dao.claimTask(requestId, employee.getAccountId());
                    if (success) {
                        request.setAttribute("message", "Bạn đã nhận việc thành công! Việc này giờ đã nằm trong danh sách của bạn.");
                    } else {
                        request.setAttribute("error", "Rất tiếc, việc này vừa được người khác nhận mất rồi. Vui lòng chọn việc khác.");
                    }
                } catch (NumberFormatException nfe) {
                    request.setAttribute("error", "Dữ liệu không hợp lệ.");
                }
            }

        } else if ("updateProgress".equals(action)) {
            String requestIdStr = request.getParameter("requestId");
            String newStatus = request.getParameter("newStatus");
            String description = request.getParameter("description");

            if (requestIdStr != null && newStatus != null) {
                // newStatus chỉ bị ràng buộc bằng <select> cố định ở client (bypass được
                // bằng POST thủ công) -- validate lại đúng tập giá trị hợp lệ ở server,
                // khớp với các option thật trong manage-employee-tasks.jsp.
                boolean validStatus = newStatus.equals("Đang xử lý")
                        || newStatus.equals("Đã hoàn thành") || newStatus.equals("Từ chối");
                String descErr = ValidationUtil.validateFreeText(description, "Mô tả cập nhật", 2000, false);
                if (!validStatus) {
                    request.setAttribute("error", "Trạng thái không hợp lệ.");
                } else if (descErr != null) {
                    request.setAttribute("error", descErr);
                } else {
                    try {
                        int requestId = Integer.parseInt(requestIdStr);
                        if (description == null || description.trim().isEmpty()) {
                            description = "Cập nhật tiến độ: " + newStatus;
                        }
                        boolean success = dao.updateTaskProgress(requestId, employee.getAccountId(), newStatus, description);
                        if (success) {
                            request.setAttribute("message", "Cập nhật tiến độ thành công! Trạng thái: " + newStatus);
                        } else {
                            request.setAttribute("error", "Có lỗi xảy ra khi cập nhật tiến độ!");
                        }
                    } catch (NumberFormatException nfe) {
                        request.setAttribute("error", "Dữ liệu không hợp lệ.");
                    }
                }
            }
        }

        // Tải lại danh sách công việc (cả 2 danh sách)
        doGet(request, response);
    }
}

