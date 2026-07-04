package controller;

import dal.ResidentDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Invoice;
import model.User;

public class ResidentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        // AuthFilter đã đảm bảo chỉ tài khoản role_id = 4 (Cư dân) đã đăng nhập mới vào được đây
        User user = (User) session.getAttribute("user");

        ResidentDAO dao = new ResidentDAO();
        int apartmentId = dao.getApartmentIdByAccount(user.getAccountId());

        List<Invoice> invoiceList = dao.getInvoicesByApartment(apartmentId);

        request.setAttribute("invoiceList", invoiceList);
        request.getRequestDispatcher("resident-dashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8"); // Tránh lỗi tiếng Việt khi gửi Form

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        ResidentDAO dao = new ResidentDAO();
        int apartmentId = dao.getApartmentIdByAccount(user.getAccountId());

        // Lấy dữ liệu từ các form yêu cầu gửi lên
        String action = request.getParameter("action");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String requestType = "";
        boolean isTimeValid = true;

        if ("repair".equals(action)) {
            requestType = "Sửa chữa";
        } else if ("parking".equals(action)) {
            requestType = "Gửi xe";
        } else if ("moving".equals(action)) {
            requestType = "Chuyển đồ";
            // KIỂM TRA RÀNG BUỘC GIỜ GIẤC: Quy định chuyển đồ từ 08:00 đến 18:00
            String moveTime = request.getParameter("moveTime"); // Định dạng "HH:mm" từ thẻ <input type="time">
            if (moveTime != null && !moveTime.isEmpty()) {
                int hour = Integer.parseInt(moveTime.split(":")[0]);
                if (hour < 8 || hour >= 18) {
                    isTimeValid = false;
                    request.setAttribute("error", "Thời gian chuyển đồ quy định từ 08:00 đến 18:00. Vui lòng chọn giờ khác!");
                }
            }
        }

        if (isTimeValid) {
            boolean success = dao.insertRequest(apartmentId, user.getAccountId(), requestType, title, description);
            if (success) {
                request.setAttribute("message", "Gửi yêu cầu '" + requestType + "' thành công! Trạng thái: Chờ duyệt.");
            } else {
                request.setAttribute("error", "Gửi yêu cầu thất bại, vui lòng thử lại.");
            }
        }

        // Sau khi xử lý POST xong, chạy lại logic doGet để tải lại trang kèm thông báo mới
        doGet(request, response);
    }
}
