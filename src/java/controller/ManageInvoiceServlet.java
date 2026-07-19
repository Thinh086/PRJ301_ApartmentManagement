/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dal.InvoiceDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Apartment;
import model.Invoice;
import model.ServiceType;
import model.User;
import util.ValidationUtil;

/**
 * Module "Quản lý hóa đơn": CHỈ Admin (role_id=1) và Ban quản lý (role_id=2)
 * được vào module này — khớp với AuthFilter (chặn hẳn Nhân viên role_id=3
 * ở tầng lọc request) và InvoiceDAO. Cả 2 vai trò đều lập hóa đơn tháng,
 * thêm chi tiết dịch vụ, đánh dấu đã thanh toán; riêng XÓA hóa đơn (không
 * thể hoàn tác) hàm canDelete() bên dưới giữ lại như 1 lớp phòng thủ thứ 2
 * phòng trường hợp sau này có ai mở rộng quyền vào module cho role khác.
 *
 * "Gửi hóa đơn" ở đây nghĩa là: khi hóa đơn được tạo cho apartment_id nào, đúng
 * cư dân đang gắn với căn hộ đó (chủ hộ nếu tự ở, hoặc người đại diện thuê nếu
 * đang cho thuê) sẽ thấy hóa đơn này ngay trên Dashboard Cư Dân của họ
 * (ResidentServlet / ResidentDAO.getInvoicesByApartment) — không cần thêm cơ
 * chế gửi email/thông báo riêng.
 */
public class ManageInvoiceServlet extends HttpServlet {

    // Lớp phòng thủ thứ 2 — hiện tại AuthFilter đã chặn hẳn role_id=3 khỏi
    // toàn bộ servlet này nên nhánh false chỉ có thể xảy ra nếu logic
    // AuthFilter thay đổi sau này; giữ lại để không phụ thuộc 100% vào 1 nơi.
    private boolean canDelete(int roleId) {
        return roleId == 1 || roleId == 2;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            InvoiceDAO dao = new InvoiceDAO();
            List<Invoice> invoiceList = dao.getAllInvoices();
            List<Apartment> apartmentList = dao.getApartmentsForBilling();
            List<ServiceType> serviceTypeList = dao.getAllServiceTypes();

            request.setAttribute("invoiceList", invoiceList);
            request.setAttribute("apartmentList", apartmentList);
            request.setAttribute("serviceTypeList", serviceTypeList);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Không thể tải danh sách hóa đơn.");
        }
        request.getRequestDispatcher("manage-invoices.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        int roleId = user != null ? user.getRoleId() : 0;

        InvoiceDAO dao = new InvoiceDAO();
        String action = request.getParameter("action");

        try {
            if ("createBill".equals(action)) {
                int apartmentId = Integer.parseInt(request.getParameter("apartmentId"));
                int month = Integer.parseInt(request.getParameter("billMonth"));
                int year = Integer.parseInt(request.getParameter("billYear"));

                if (month < 1 || month > 12) {
                    request.setAttribute("error", "Tháng không hợp lệ.");
                } else if (year < 2000 || year > 2100) {
                    request.setAttribute("error", "Năm không hợp lệ.");
                } else {
                    int billId = dao.createInvoice(apartmentId, month, year);
                    if (billId > 0) {
                        request.setAttribute("message", "Đã tạo hóa đơn tháng " + month + "/" + year
                                + " và gửi tới căn hộ — hóa đơn đang trống, hãy thêm từng dịch vụ ở khung vừa mở bên dưới.");
                        request.setAttribute("newBillId", billId);
                    } else {
                        request.setAttribute("error", "Căn hộ này đã có hóa đơn cho tháng/năm đã chọn.");
                    }
                }

            } else if ("addDetail".equals(action)) {
                int billId = Integer.parseInt(request.getParameter("billId"));
                int serviceTypeId = Integer.parseInt(request.getParameter("serviceTypeId"));
                double quantity = Double.parseDouble(request.getParameter("quantity"));
                double unitPrice = Double.parseDouble(request.getParameter("unitPrice"));
                String note = request.getParameter("note");

                // quantity/unitPrice chỉ có "min" ở <input> phía client (bypass được
                // bằng POST thủ công) -- validate lại ở server để không tạo được dòng
                // hóa đơn với số lượng/đơn giá âm hoặc bằng 0. note giới hạn 200 ký tự
                // khớp cột BillDetail.note NVARCHAR(200).
                String noteErr = ValidationUtil.validateFreeText(note, "Ghi chú", 200, false);
                if (quantity <= 0 || unitPrice < 0) {
                    request.setAttribute("error", "Số lượng phải lớn hơn 0 và đơn giá không được âm.");
                    request.setAttribute("newBillId", billId);
                } else if (noteErr != null) {
                    request.setAttribute("error", noteErr);
                    request.setAttribute("newBillId", billId);
                } else {
                    boolean ok = dao.addBillDetail(billId, serviceTypeId, quantity, unitPrice, note);
                    request.setAttribute(ok ? "message" : "error",
                            ok ? "Đã thêm chi tiết dịch vụ vào hóa đơn." : "Thêm chi tiết dịch vụ thất bại.");
                    request.setAttribute("newBillId", billId);
                }

            } else if ("deleteDetail".equals(action)) {
                int detailId = Integer.parseInt(request.getParameter("detailId"));
                int billId = Integer.parseInt(request.getParameter("billId"));
                boolean ok = dao.deleteBillDetail(detailId, billId);
                request.setAttribute(ok ? "message" : "error",
                        ok ? "Đã xóa dòng dịch vụ." : "Xóa dòng dịch vụ thất bại.");
                request.setAttribute("newBillId", billId);

            } else if ("markPaid".equals(action)) {
                int billId = Integer.parseInt(request.getParameter("billId"));
                boolean paid = "true".equals(request.getParameter("paid"));
                boolean ok = dao.setPaidStatus(billId, paid);
                request.setAttribute(ok ? "message" : "error",
                        ok ? (paid ? "Đã đánh dấu hóa đơn đã thanh toán." : "Đã đánh dấu hóa đơn chưa thanh toán.")
                                : "Cập nhật trạng thái thất bại.");
                request.setAttribute("newBillId", billId);

            } else if ("deleteBill".equals(action)) {
                if (!canDelete(roleId)) {
                    request.setAttribute("error", "Bạn không có quyền xóa hóa đơn. Chỉ Admin/Ban quản lý mới được phép.");
                } else {
                    int billId = Integer.parseInt(request.getParameter("billId"));
                    boolean ok = dao.deleteInvoice(billId);
                    request.setAttribute(ok ? "message" : "error",
                            ok ? "Đã xóa hóa đơn." : "Xóa hóa đơn thất bại.");
                }
            }
        } catch (NumberFormatException nfe) {
            request.setAttribute("error", "Dữ liệu nhập không hợp lệ.");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Có lỗi xảy ra trong quá trình xử lý.");
        }

        // Chạy lại doGet để tải lại danh sách hóa đơn mới nhất kèm thông báo
        doGet(request, response);
    }
}
