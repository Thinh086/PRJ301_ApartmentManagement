package dal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Apartment;

public class ApartmentDAO {

    // 1. Lấy danh sách căn hộ kèm tên chủ hộ và người thuê ĐANG HIỆU LỰC
    //    (end_date IS NULL) — trước đây không lọc end_date nên nếu 1 căn hộ có
    //    lịch sử nhiều chủ/nhiều người thuê thì JOIN có thể ra nhiều dòng trùng
    //    hoặc lấy nhầm 1 người đã kết thúc hợp đồng từ lâu.
    public List<Apartment> getAllApartments() {
        List<Apartment> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT a.apartment_id AS id, a.apartment_code AS room_number, "
                       + "       a.floor AS floor, a.area AS area, "
                       + "       o_acc.account_id AS owner_account_id, o_acc.full_name AS owner_name, "
                       + "       r_acc.account_id AS tenant_account_id, r_acc.full_name AS tenant_name, "
                       + "       (SELECT STRING_AGG(res.full_name, ', ') "
                       + "        FROM Resident res WHERE res.apartment_id = a.apartment_id) AS members_list "
                       + "FROM Apartment a "
                       + "LEFT JOIN ApartmentOwner ao ON a.apartment_id = ao.apartment_id AND ao.end_date IS NULL "
                       + "LEFT JOIN Account o_acc ON ao.account_id = o_acc.account_id "
                       + "LEFT JOIN ApartmentRental ar ON a.apartment_id = ar.apartment_id AND ar.end_date IS NULL "
                       + "LEFT JOIN Account r_acc ON ar.tenant_account_id = r_acc.account_id";
            
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Apartment apt = new Apartment();
                apt.setId(rs.getInt("id"));
                apt.setRoomNumber(rs.getString("room_number"));
                int floorVal = rs.getInt("floor");
                apt.setFloor(rs.wasNull() ? null : floorVal);
                double areaVal = rs.getDouble("area");
                apt.setArea(rs.wasNull() ? null : areaVal);
                apt.setOwnerName(rs.getString("owner_name") != null ? rs.getString("owner_name") : "Chưa có");
                apt.setTenantName(rs.getString("tenant_name") != null ? rs.getString("tenant_name") : "Trống");
                apt.setMembersList(rs.getString("members_list") != null ? rs.getString("members_list") : "Không có");
                int ownerAccId = rs.getInt("owner_account_id");
                apt.setOwnerAccountId(rs.wasNull() ? null : ownerAccId);
                int tenantAccId = rs.getInt("tenant_account_id");
                apt.setTenantAccountId(rs.wasNull() ? null : tenantAccId);
                list.add(apt);
            }
        } catch (Exception e) {         
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return list;
    }

    // 2. Cập nhật thông tin cơ bản của căn hộ (mã phòng, tầng, diện tích).
    // floor/area truyền null nếu ô tương ứng để trống trên form sửa.
    public boolean updateApartment(int id, String roomNumber, Integer floor, Double area) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "UPDATE Apartment SET apartment_code = ?, floor = ?, area = ? WHERE apartment_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, roomNumber);
            if (floor != null) {
                ps.setInt(2, floor);
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            if (area != null) {
                ps.setDouble(3, area);
            } else {
                ps.setNull(3, java.sql.Types.DOUBLE);
            }
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // 2b. Thêm 1 căn hộ TRỐNG mới (VD: chung cư xây thêm block/tầng mới).
    // apartment_id tự sinh (IDENTITY, không cần nhập tay); trạng thái mặc định
    // 'Trống', chưa có chủ hộ/người thuê nào — gán sau ở "Quản lý căn hộ".
    // Định dạng apartment_code được kiểm tra ở Servlet trước khi gọi hàm này.
    // @return null nếu thành công, hoặc thông báo lỗi cụ thể nếu thất bại.
    public String addApartment(String apartmentCode, Integer floor, Double area) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "INSERT INTO Apartment (apartment_code, floor, area, status) VALUES (?, ?, ?, N'Trống')";
            ps = conn.prepareStatement(sql);
            ps.setString(1, apartmentCode);
            if (floor != null) {
                ps.setInt(2, floor);
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            if (area != null) {
                ps.setDouble(3, area);
            } else {
                ps.setNull(3, java.sql.Types.DOUBLE);
            }
            ps.executeUpdate();
            return null;
        } catch (Exception e) {
            // Vi phạm UNIQUE constraint trên apartment_code -> báo lỗi rõ ràng thay vì lỗi SQL thô
            if (e.getMessage() != null && e.getMessage().toUpperCase().contains("UNIQUE")) {
                return "Mã căn hộ \"" + apartmentCode + "\" đã tồn tại, hãy chọn mã khác.";
            }
            e.printStackTrace();
            return "Có lỗi xảy ra khi thêm căn hộ.";
        } finally {
            try { if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // ============================================================
    // CÁC HÀM DÙNG CHUNG connection/transaction đang mở (không tự mở/đóng
    // Connection riêng) — để gán/gỡ chủ hộ & người thuê cho 1 căn hộ.
    // Dùng bởi cả ManageApartmentServlet (sửa căn hộ thủ công) và
    // ResidentProfileDAO (tự động gán khi tạo tài khoản từ hồ sơ cư dân),
    // tránh viết trùng 2 nơi rồi bị lệch nhau.
    // ============================================================

    // Lấy account_id chủ hộ đang hiệu lực (end_date IS NULL) của căn hộ, null nếu chưa có
    public Integer getActiveOwnerAccountId(Connection conn, int apartmentId) throws SQLException {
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
    public Integer getActiveTenantAccountId(Connection conn, int apartmentId) throws SQLException {
        String sql = "SELECT TOP 1 tenant_account_id FROM ApartmentRental "
                + "WHERE apartment_id = ? AND end_date IS NULL ORDER BY rental_id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, apartmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    public void insertApartmentOwner(Connection conn, int apartmentId, int ownerAccountId) throws SQLException {
        String sql = "INSERT INTO ApartmentOwner (apartment_id, account_id, start_date) VALUES (?, ?, GETDATE())";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, apartmentId);
            ps.setInt(2, ownerAccountId);
            ps.executeUpdate();
        }
    }

    // Kết thúc bản ghi ApartmentOwner đang hiệu lực của căn hộ (đặt end_date) —
    // dùng khi đổi sang chủ hộ khác, hoặc bỏ chọn (gán về "Chưa có").
    public void endActiveOwnership(Connection conn, int apartmentId) throws SQLException {
        String sql = "UPDATE ApartmentOwner SET end_date = GETDATE() WHERE apartment_id = ? AND end_date IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, apartmentId);
            ps.executeUpdate();
        }
    }

    public void insertApartmentRental(Connection conn, int apartmentId, Integer ownerAccountId, int tenantAccountId)
            throws SQLException {
        if (ownerAccountId == null) {
            // ApartmentRental yêu cầu owner_account_id NOT NULL: nếu chưa xác định được chủ hộ
            // thì không thể tạo hợp lệ bản ghi thuê.
            throw new SQLException("Căn hộ chưa có chủ hộ nên không thể thêm người thuê lại.");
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

    public void endActiveRental(Connection conn, int apartmentId) throws SQLException {
        String sql = "UPDATE ApartmentRental SET end_date = GETDATE() WHERE apartment_id = ? AND end_date IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, apartmentId);
            ps.executeUpdate();
        }
    }
}

