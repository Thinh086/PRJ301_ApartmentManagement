package controller;

import dal.RegistrationDAO;
import dal.ResidentDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Invoice;
import model.MoveRegistration;
import model.User;
import model.VehicleRegistration;
import util.ValidationUtil;

public class ResidentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        // AuthFilter đã đảm bảo chỉ role_id = 4 (Chủ căn hộ) hoặc 5 (Đại diện thuê) đã đăng nhập mới vào được đây
        User user = (User) session.getAttribute("user");

        ResidentDAO dao = new ResidentDAO();
        int apartmentId = dao.getApartmentIdByAccount(user.getAccountId());

        List<Invoice> invoiceList = dao.getInvoicesByApartment(apartmentId);
        List<model.Request> myRepairProgress = dao.getMyRepairProgress(apartmentId);

        RegistrationDAO regDao = new RegistrationDAO();
        List<VehicleRegistration> myVehicleRegs = regDao.getVehicleRegistrationsByApartment(apartmentId);
        List<MoveRegistration> myMoveRegs = regDao.getMoveRegistrationsByApartment(apartmentId);

        request.setAttribute("invoiceList", invoiceList);
        request.setAttribute("myRepairProgress", myRepairProgress);
        request.setAttribute("myVehicleRegs", myVehicleRegs);
        request.setAttribute("myMoveRegs", myMoveRegs);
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

        // Tài khoản chưa gắn với căn hộ nào (dữ liệu bất thường, VD: chủ hộ vừa bị
        // kết thúc hợp đồng nhưng account vẫn active) -> chặn sớm với thông báo rõ
        // ràng, thay vì để INSERT thất bại vì vi phạm FK (apartment_id) rồi báo lỗi
        // chung chung "thất bại, vui lòng thử lại" không rõ nguyên nhân.
        if (apartmentId <= 0 && ("repair".equals(action) || "parking".equals(action) || "moving".equals(action))) {
            request.setAttribute("error",
                    "Tài khoản của bạn hiện chưa được gán với căn hộ nào. Vui lòng liên hệ Ban quản lý.");
            doGet(request, response);
            return;
        }

        if ("repair".equals(action)) {
            // Sửa chữa / vệ sinh: dùng chung bảng ServiceRequest (không có bảng
            // chuyên biệt cho việc này trong schema, và bản chất đúng là 1 yêu cầu
            // tự do cần Ban quản lý phê duyệt + giao việc).
            String title = request.getParameter("title");
            String description = request.getParameter("description");

            // title khớp cột ServiceRequest.title NVARCHAR(200); description là
            // NVARCHAR(MAX) trong DB (không giới hạn cứng) nhưng vẫn chặn 1 mức hợp
            // lý ở tầng ứng dụng để tránh người dùng dán nội dung quá dài.
            String err = ValidationUtil.validateFreeText(title, "Tiêu đề yêu cầu", 200, true);
            if (err == null) err = ValidationUtil.validateFreeText(description, "Mô tả chi tiết", 2000, false);

            if (err != null) {
                request.setAttribute("error", err);
            } else {
                boolean success = dao.insertRequest(apartmentId, user.getAccountId(), "Sửa chữa", title, description);
                request.setAttribute(success ? "message" : "error",
                        success ? "Gửi yêu cầu sửa chữa thành công! Trạng thái: Chờ duyệt."
                                : "Gửi yêu cầu thất bại, vui lòng thử lại.");
            }

        } else if ("parking".equals(action)) {
            // Đăng ký trông xe: lưu vào VehicleRegistration (có vehicle_type,
            // license_plate riêng) thay vì nhét chung vào ServiceRequest.
            String vehicleType = request.getParameter("vehicleType");
            String licensePlate = request.getParameter("licensePlate");

            // vehicle_type chỉ bị ràng buộc bằng <select> ở client (bypass được bằng
            // POST thủ công) -- validate lại đúng 3 giá trị hợp lệ ở server.
            // license_plate không bắt buộc (xe đạp thường không có) nhưng nếu có
            // nhập thì phải đúng khuôn dạng biển số VN.
            String vtErr = (vehicleType == null || !(vehicleType.equals("Xe máy") || vehicleType.equals("Ô tô") || vehicleType.equals("Xe đạp")))
                    ? "Loại xe không hợp lệ." : null;
            String plateErr = vtErr == null ? ValidationUtil.validateLicensePlate(licensePlate) : null;

            if (vtErr != null || plateErr != null) {
                request.setAttribute("error", vtErr != null ? vtErr : plateErr);
            } else {
                RegistrationDAO regDao = new RegistrationDAO();
                boolean success = regDao.insertVehicleRegistration(apartmentId, user.getAccountId(), vehicleType, licensePlate);
                request.setAttribute(success ? "message" : "error",
                        success ? "Gửi đăng ký trông xe thành công! Trạng thái: Chờ duyệt."
                                : "Gửi đăng ký thất bại, vui lòng thử lại.");
            }

        } else if ("cancelVehicle".equals(action)) {
            // Cư dân bấm "Hủy đăng ký" trên chính đăng ký trông xe của mình.
            String regIdStr = request.getParameter("regId");
            boolean success = false;
            if (regIdStr != null) {
                try {
                    int regId = Integer.parseInt(regIdStr);
                    RegistrationDAO regDao = new RegistrationDAO();
                    success = regDao.cancelVehicleRegistration(regId, user.getAccountId());
                } catch (NumberFormatException ex) {
                    success = false;
                }
            }
            request.setAttribute(success ? "message" : "error",
                    success ? "Hủy đăng ký trông xe thành công!"
                            : "Hủy đăng ký thất bại, vui lòng thử lại.");

        } else if ("moving".equals(action)) {
            // Đăng ký chuyển đồ vào/ra: lưu vào MoveRegistration (có move_type,
            // move_date, time_slot riêng) thay vì nhét chung vào ServiceRequest.
            String moveType = request.getParameter("moveType"); // 'Vào' hoặc 'Ra'
            String moveDate = request.getParameter("moveDate");
            String moveTime = request.getParameter("moveTime"); // "HH:mm" từ <input type="time">
            String description = request.getParameter("description");

            // move_type và moveTime chỉ có "required" ở client -- validate lại ở
            // server để không lưu được bản ghi thiếu giờ hoặc hình thức không hợp lệ.
            boolean isTimeValid = true;
            if (moveType == null || !(moveType.equals("Vào") || moveType.equals("Ra"))) {
                isTimeValid = false;
                request.setAttribute("error", "Hình thức chuyển đồ không hợp lệ.");
            } else if (moveDate == null || moveDate.trim().isEmpty()) {
                isTimeValid = false;
                request.setAttribute("error", "Vui lòng chọn ngày chuyển đồ.");
            } else if (moveTime == null || moveTime.trim().isEmpty()) {
                isTimeValid = false;
                request.setAttribute("error", "Vui lòng chọn khung giờ chuyển đồ.");
            } else {
                // moveDate chỉ bị ràng buộc bằng min="hôm nay" ở <input type="date"> phía
                // client (bypass được bằng POST thủ công) -- validate lại ở server để
                // không lưu được đăng ký chuyển đồ vào một ngày đã qua, cùng mức độ chặt
                // chẽ đang áp dụng cho khung giờ 08:00-18:00 ngay bên dưới.
                try {
                    java.time.LocalDate parsedMoveDate = java.time.LocalDate.parse(moveDate);
                    if (parsedMoveDate.isBefore(java.time.LocalDate.now())) {
                        isTimeValid = false;
                        request.setAttribute("error", "Ngày chuyển đồ không được là ngày trong quá khứ.");
                    }
                } catch (Exception dateEx) {
                    isTimeValid = false;
                    request.setAttribute("error", "Ngày chuyển đồ không hợp lệ.");
                }
            }

            if (isTimeValid) {
                // KIỂM TRA RÀNG BUỘC GIỜ GIẤC: Quy định chuyển đồ từ 08:00 đến 18:00
                int hour = Integer.parseInt(moveTime.split(":")[0]);
                if (hour < 8 || hour >= 18) {
                    isTimeValid = false;
                    request.setAttribute("error", "Thời gian chuyển đồ quy định từ 08:00 đến 18:00. Vui lòng chọn giờ khác!");
                }
            }

            if (isTimeValid) {
                // Khớp cột MoveRegistration.description NVARCHAR(500)
                String descErr = ValidationUtil.validateFreeText(description, "Danh sách đồ đạc", 500, true);
                if (descErr != null) {
                    isTimeValid = false;
                    request.setAttribute("error", descErr);
                }
            }

            if (isTimeValid) {
                RegistrationDAO regDao = new RegistrationDAO();
                boolean success = regDao.insertMoveRegistration(apartmentId, user.getAccountId(), moveType, moveDate, moveTime, description);
                request.setAttribute(success ? "message" : "error",
                        success ? "Gửi đăng ký chuyển đồ thành công! Trạng thái: Chờ duyệt."
                                : "Gửi đăng ký thất bại, vui lòng thử lại.");
            }
        }

        // Sau khi xử lý POST xong, chạy lại logic doGet để tải lại trang kèm thông báo mới
        doGet(request, response);
    }
}
