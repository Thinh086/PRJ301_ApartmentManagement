package controller;

import dal.ApartmentDAO;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Apartment;

public class ManageApartmentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            ApartmentDAO dao = new ApartmentDAO();
            List<Apartment> list = dao.getAllApartments();
            request.setAttribute("apartments", list);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", e.getMessage());
        }
        request.getRequestDispatcher("manage-apartments.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Lấy dữ liệu từ Form chỉnh sửa căn hộ gửi lên
        String apartmentIdStr = request.getParameter("apartmentId");
        String roomNumber = request.getParameter("roomNumber");
        String ownerName = request.getParameter("ownerName");
        String tenantName = request.getParameter("tenantName");
        String membersList = request.getParameter("membersList");

        if (apartmentIdStr != null && roomNumber != null) {
            int apartmentId = Integer.parseInt(apartmentIdStr);
            dal.DBContext db = new dal.DBContext();
            Connection conn = null;
            PreparedStatement psUpdateApt = null;
            PreparedStatement psDeleteResidents = null;
            PreparedStatement psInsertResident = null;

            try {
                conn = db.getConnection();
                conn.setAutoCommit(false);

                // Cập nhật số phòng trong bảng Apartment
                String sqlUpdateApt = "UPDATE Apartment SET apartment_code = ? WHERE apartment_id = ?";
                psUpdateApt = conn.prepareStatement(sqlUpdateApt);
                psUpdateApt.setString(1, roomNumber);
                psUpdateApt.setInt(2, apartmentId);
                psUpdateApt.executeUpdate();

                // Cập nhật tên Chủ căn hộ: nếu căn hộ CHƯA có chủ (chưa có dòng ApartmentOwner)
                // thì phải tạo mới Account + ApartmentOwner, không chỉ UPDATE (trước đây UPDATE
                // vào subquery rỗng nên không có tác dụng gì và dữ liệu bị mất im lặng).
                Integer ownerAccountId = getActiveOwnerAccountId(conn, apartmentId);
                if (ownerName != null && !ownerName.trim().isEmpty()) {
                    if (ownerAccountId != null) {
                        updateAccountFullName(conn, ownerAccountId, ownerName.trim());
                    } else {
                        int newOwnerId = createAccountForApartment(conn, ownerName.trim(), 4, apartmentId, "chu");
                        insertApartmentOwner(conn, apartmentId, newOwnerId);
                        ownerAccountId = newOwnerId;
                    }
                }

                // Cập nhật Người thuê lại (nếu có). Cùng lỗi như trên: nếu căn hộ CHƯA có
                // người thuê (chưa có dòng ApartmentRental đang hiệu lực) thì phải tạo mới
                // Account + ApartmentRental thay vì chỉ UPDATE vào một bản ghi không tồn tại.
                Integer tenantAccountId = getActiveTenantAccountId(conn, apartmentId);
                if (tenantName != null && !tenantName.trim().isEmpty()) {
                    if (tenantAccountId != null) {
                        updateAccountFullName(conn, tenantAccountId, tenantName.trim());
                    } else {
                        int newTenantId = createAccountForApartment(conn, tenantName.trim(), 5, apartmentId, "thue");
                        insertApartmentRental(conn, apartmentId, ownerAccountId, newTenantId);
                    }
                } else if (tenantAccountId != null) {
                    // Ô "Người thuê lại" bị để trống -> căn hộ không còn người thuê nữa,
                    // kết thúc bản ghi thuê hiện tại (đặt end_date).
                    endActiveRental(conn, apartmentId);
                }

                // Cập nhật danh sách thành viên sinh sống (Resident)
                String sqlDeleteResidents = "DELETE FROM Resident WHERE apartment_id = ?";
                psDeleteResidents = conn.prepareStatement(sqlDeleteResidents);
                psDeleteResidents.setInt(1, apartmentId);
                psDeleteResidents.executeUpdate();

                if (membersList != null && !membersList.trim().isEmpty()) {
                    String[] residents = membersList.split(",");
                    String sqlInsertResident = "INSERT INTO Resident (apartment_id, full_name) VALUES (?, ?)";
                    psInsertResident = conn.prepareStatement(sqlInsertResident);

                    for (String resName : residents) {
                        if (!resName.trim().isEmpty()) {
                            psInsertResident.setInt(1, apartmentId);
                            psInsertResident.setString(2, resName.trim());
                            psInsertResident.addBatch();
                        }
                    }
                    psInsertResident.executeBatch();
                }

                conn.commit();
                request.setAttribute("message", "Cập nhật thông tin căn hộ thành công!");

            } catch (Exception e) {
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
                e.printStackTrace();
                request.setAttribute("error", "Có lỗi xảy ra trong quá trình cập nhật.");
            } finally {
                try {
                    if (psUpdateApt != null) {
                        psUpdateApt.close();
                    }
                    if (psDeleteResidents != null) {
                        psDeleteResidents.close();
                    }
                    if (psInsertResident != null) {
                        psInsertResident.close();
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

    // Lấy account_id chủ hộ đang hiệu lực (end_date IS NULL) của căn hộ, null nếu chưa có
    private Integer getActiveOwnerAccountId(Connection conn, int apartmentId) throws java.sql.SQLException {
        String sql = "SELECT TOP 1 account_id FROM ApartmentOwner "
                + "WHERE apartment_id = ? AND end_date IS NULL ORDER BY owner_id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, apartmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    // Lấy account_id người thuê đang hiệu lực (end_date IS NULL) của căn hộ, null nếu chưa có
    private Integer getActiveTenantAccountId(Connection conn, int apartmentId) throws java.sql.SQLException {
        String sql = "SELECT TOP 1 tenant_account_id FROM ApartmentRental "
                + "WHERE apartment_id = ? AND end_date IS NULL ORDER BY rental_id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, apartmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    private void updateAccountFullName(Connection conn, int accountId, String fullName) throws java.sql.SQLException {
        String sql = "UPDATE Account SET full_name = ? WHERE account_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setInt(2, accountId);
            ps.executeUpdate();
        }
    }

    // Tạo Account mới (Chủ hộ role_id=4 hoặc Người thuê role_id=5) khi căn hộ chưa có sẵn
    // liên kết để gán tên. Username được sinh tự động và đảm bảo không trùng.
    private int createAccountForApartment(Connection conn, String fullName, int roleId, int apartmentId, String prefix)
            throws java.sql.SQLException {
        String username = prefix + apartmentId + "_" + System.currentTimeMillis() % 100000;
        String sql = "INSERT INTO Account (username, password, full_name, role_id, is_active) "
                + "VALUES (?, '123456', ?, ?, 1)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, fullName);
            ps.setInt(3, roleId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new java.sql.SQLException("Không thể tạo tài khoản mới cho căn hộ.");
    }

    private void insertApartmentOwner(Connection conn, int apartmentId, int ownerAccountId) throws java.sql.SQLException {
        String sql = "INSERT INTO ApartmentOwner (apartment_id, account_id, start_date) VALUES (?, ?, GETDATE())";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, apartmentId);
            ps.setInt(2, ownerAccountId);
            ps.executeUpdate();
        }
    }

    private void insertApartmentRental(Connection conn, int apartmentId, Integer ownerAccountId, int tenantAccountId)
            throws java.sql.SQLException {
        if (ownerAccountId == null) {
            // ApartmentRental yêu cầu owner_account_id NOT NULL: nếu chưa xác định được chủ hộ
            // thì không thể tạo hợp lệ bản ghi thuê.
            throw new java.sql.SQLException("Căn hộ chưa có chủ hộ nên không thể thêm người thuê lại.");
        }
        String sql = "INSERT INTO ApartmentRental (apartment_id, owner_account_id, tenant_account_id, start_date) "
                + "VALUES (?, ?, ?, GETDATE())";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, apartmentId);
            ps.setInt(2, ownerAccountId);
            ps.setInt(3, tenantAccountId);
            ps.executeUpdate();
        }
    }

    private void endActiveRental(Connection conn, int apartmentId) throws java.sql.SQLException {
        String sql = "UPDATE ApartmentRental SET end_date = GETDATE() WHERE apartment_id = ? AND end_date IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, apartmentId);
            ps.executeUpdate();
        }
    }
}
