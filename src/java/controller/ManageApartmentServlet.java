package controller;

import dal.AccountDAO;
import dal.ApartmentDAO;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Objects;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Apartment;
import model.User;
import util.ValidationUtil;

/**
 * Quản lý căn hộ: gán chủ hộ / người thuê cho từng căn hộ bằng cách CHỌN từ
 * danh sách tài khoản đã có sẵn (role Chủ căn hộ / Người thuê), thay vì gõ tên
 * tự do — tránh việc hệ thống hiểu nhầm 2 tài khoản khác nhau chỉ vì tên giống
 * nhau, hoặc vô tình đổi tên tài khoản đang gán cho căn hộ khác. Muốn thêm 1
 * người hoàn toàn mới, tạo tài khoản của họ ở "Quản trị tài khoản" trước
 * (hoặc — từ nay — thêm hồ sơ ở "Quản lý cư dân" rồi cấp tài khoản dựa trên
 * hồ sơ đó, xem ManageResidentServlet + dal.ResidentProfileDAO).
 *
 * LƯU Ý: Trang này KHÔNG còn sửa danh sách "Thành viên sinh sống" nữa — việc
 * đó chuyển hẳn sang module "Quản lý cư dân" (ManageResidentServlet) với đầy
 * đủ hồ sơ (ngày sinh, CCCD, quan hệ...), tránh 2 nơi cùng ghi đè bảng
 * Resident đè mất dữ liệu của nhau.
 */
public class ManageApartmentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            ApartmentDAO dao = new ApartmentDAO();
            List<Apartment> list = dao.getAllApartments();
            request.setAttribute("apartments", list);

            // Danh sách tài khoản role Chủ căn hộ (4) / Người thuê (5) để đổ vào
            // dropdown gán căn hộ — chỉ hiện tài khoản THẬT đã tạo ở Quản trị tài khoản.
            AccountDAO accountDao = new AccountDAO();
            List<User> ownerAccounts = accountDao.getAccountsByRole(4);
            List<User> tenantAccounts = accountDao.getAccountsByRole(5);
            request.setAttribute("ownerAccounts", ownerAccounts);
            request.setAttribute("tenantAccounts", tenantAccounts);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", e.getMessage());
        }
        request.getRequestDispatcher("manage-apartments.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        // Thêm căn hộ TRỐNG mới (VD: chung cư xây thêm block/tầng) — tách riêng
        // khỏi luồng sửa căn hộ bên dưới, không cần apartmentId vì id tự sinh.
        if ("addApartment".equals(action)) {
            String newCode = request.getParameter("newApartmentCode");
            newCode = newCode != null ? newCode.trim().toUpperCase() : "";

            // Định dạng bắt buộc: 1 CHỮ CÁI + đúng 3 CHỮ SỐ, khớp quy ước đang dùng
            // (A101, B205, C301...) — chữ cái là block/dãy nhà, 3 số là tầng+số phòng.
            if (!newCode.matches("^[A-Z][0-9]{3}$")) {
                request.getSession().setAttribute("flashError",
                        "Mã căn hộ không đúng định dạng — cần 1 chữ cái + 3 chữ số, VD: A101, B205.");
                response.sendRedirect("ManageApartmentServlet");
                return;
            }

            // Tầng/diện tích không bắt buộc, nhưng nếu có nhập thì không được là số âm.
            String floorErr = ValidationUtil.validatePositiveInt(request.getParameter("newFloor"), "Tầng", 0, 200);
            String areaErr = ValidationUtil.validateNonNegativeDouble(request.getParameter("newArea"), "Diện tích");
            if (floorErr != null || areaErr != null) {
                request.getSession().setAttribute("flashError", floorErr != null ? floorErr : areaErr);
            } else {
                Integer floor = parseNullableInt(request.getParameter("newFloor"));
                Double area = parseNullableDouble(request.getParameter("newArea"));
                ApartmentDAO aptDao = new ApartmentDAO();
                String err = aptDao.addApartment(newCode, floor, area);
                request.getSession().setAttribute(err == null ? "flashMessage" : "flashError",
                        err == null ? "Đã thêm căn hộ trống mới: " + newCode + "." : err);
            }
            response.sendRedirect("ManageApartmentServlet");
            return;
        }

        // 1. Lấy dữ liệu từ Form chỉnh sửa căn hộ gửi lên
        String apartmentIdStr = request.getParameter("apartmentId");
        String roomNumber = request.getParameter("roomNumber");
        Integer ownerAccountId = parseNullableInt(request.getParameter("ownerAccountId"));
        Integer tenantAccountId = parseNullableInt(request.getParameter("tenantAccountId"));
        Integer floor = parseNullableInt(request.getParameter("floor"));
        Double area = parseNullableDouble(request.getParameter("area"));

        if (apartmentIdStr != null && roomNumber != null) {
            String normalizedCode = roomNumber.trim().toUpperCase();

            // Cùng định dạng bắt buộc như lúc THÊM căn hộ mới (1 chữ cái + 3 chữ số,
            // VD: A101, B205) — trước đây chỗ SỬA lại không kiểm tra gì, có thể đổi
            // mã căn hộ thành bất kỳ chuỗi nào, phá vỡ quy ước đang dùng trong hệ thống.
            if (!normalizedCode.matches("^[A-Z][0-9]{3}$")) {
                request.getSession().setAttribute("flashError",
                        "Mã căn hộ không đúng định dạng — cần 1 chữ cái + 3 chữ số, VD: A101, B205.");
                response.sendRedirect("ManageApartmentServlet");
                return;
            }
            roomNumber = normalizedCode;

            // Tầng/diện tích không bắt buộc, nhưng nếu có nhập thì không được là số âm.
            String floorErr = ValidationUtil.validatePositiveInt(request.getParameter("floor"), "Tầng", 0, 200);
            String areaErr = ValidationUtil.validateNonNegativeDouble(request.getParameter("area"), "Diện tích");
            if (floorErr != null || areaErr != null) {
                request.getSession().setAttribute("flashError", floorErr != null ? floorErr : areaErr);
                response.sendRedirect("ManageApartmentServlet");
                return;
            }

            int apartmentId;
            try {
                apartmentId = Integer.parseInt(apartmentIdStr);
            } catch (NumberFormatException nfe) {
                request.getSession().setAttribute("flashError", "Dữ liệu căn hộ không hợp lệ.");
                response.sendRedirect("ManageApartmentServlet");
                return;
            }
            dal.DBContext db = new dal.DBContext();
            ApartmentDAO aptDao = new ApartmentDAO();
            Connection conn = null;
            PreparedStatement psUpdateApt = null;

            try {
                conn = db.getConnection();
                conn.setAutoCommit(false);

                // Cập nhật số phòng, tầng, diện tích trong bảng Apartment
                String sqlUpdateApt = "UPDATE Apartment SET apartment_code = ?, floor = ?, area = ? WHERE apartment_id = ?";
                psUpdateApt = conn.prepareStatement(sqlUpdateApt);
                psUpdateApt.setString(1, roomNumber);
                if (floor != null) {
                    psUpdateApt.setInt(2, floor);
                } else {
                    psUpdateApt.setNull(2, java.sql.Types.INTEGER);
                }
                if (area != null) {
                    psUpdateApt.setDouble(3, area);
                } else {
                    psUpdateApt.setNull(3, java.sql.Types.DOUBLE);
                }
                psUpdateApt.setInt(4, apartmentId);
                psUpdateApt.executeUpdate();

                // Gán chủ căn hộ: CHỈ liên kết tới account_id đã CHỌN (tài khoản có sẵn),
                // không bao giờ tạo tài khoản mới hay đổi tên tài khoản khác ở đây nữa.
                // Nếu người được chọn khác với chủ hộ hiện tại -> kết thúc gán cũ rồi gán mới.
                Integer currentOwnerId = aptDao.getActiveOwnerAccountId(conn, apartmentId);
                if (!Objects.equals(currentOwnerId, ownerAccountId)) {
                    if (currentOwnerId != null) {
                        aptDao.endActiveOwnership(conn, apartmentId);
                    }
                    if (ownerAccountId != null) {
                        aptDao.insertApartmentOwner(conn, apartmentId, ownerAccountId);
                    }
                }
                // account_id chủ hộ SAU khi cập nhật ở trên, dùng để ghi vào
                // ApartmentRental.owner_account_id (cột NOT NULL) bên dưới.
                Integer ownerIdAfterUpdate = ownerAccountId != null ? ownerAccountId : currentOwnerId;

                // Gán người thuê lại: tương tự, chỉ liên kết account_id đã chọn.
                Integer currentTenantId = aptDao.getActiveTenantAccountId(conn, apartmentId);
                if (!Objects.equals(currentTenantId, tenantAccountId)) {
                    if (currentTenantId != null) {
                        aptDao.endActiveRental(conn, apartmentId);
                    }
                    if (tenantAccountId != null) {
                        aptDao.insertApartmentRental(conn, apartmentId, ownerIdAfterUpdate, tenantAccountId);
                    }
                }

                conn.commit();
                request.getSession().setAttribute("flashMessage", "Cập nhật thông tin căn hộ thành công!");

            } catch (Exception e) {
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                e.printStackTrace();
                request.getSession().setAttribute("flashError", "Có lỗi xảy ra trong quá trình cập nhật.");
            } finally {
                try {
                    if (psUpdateApt != null) {
                        psUpdateApt.close();
                    }
                    if (conn != null) {
                        conn.close();
                    }
                } catch (Exception e) {
                }
            }
        }

        response.sendRedirect("ManageApartmentServlet");
    }

    // Chuỗi rỗng/null từ dropdown ("-- Chưa gán --") -> null; có giá trị -> parse Integer.
    private Integer parseNullableInt(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Ô "Tầng"/"Diện tích" khi thêm căn hộ mới có thể để trống -> null.
    private Double parseNullableDouble(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
