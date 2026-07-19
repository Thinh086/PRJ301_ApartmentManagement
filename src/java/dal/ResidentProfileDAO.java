/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Resident;

/**
 * DAO cho module "Quản lý cư dân": hồ sơ từng người thực tế sống trong 1 căn
 * hộ (có hoặc không có tài khoản đăng nhập đi kèm).
 *
 * Điểm quan trọng nhất: provisionAccountForResident() — cấp tài khoản MỚI
 * dựa trên 1 hồ sơ cư dân ĐÃ CÓ SẴN, thay vì gõ tên tự do như trước. Vì hồ
 * sơ cư dân đã biết chính xác apartment_id, nên tài khoản mới tạo ra sẽ tự
 * động được gán làm chủ hộ/người thuê của ĐÚNG căn hộ đó — không còn tình
 * trạng hệ thống hiểu nhầm thành 2 người khác nhau.
 */
public class ResidentProfileDAO {

    // 1. Toàn bộ hồ sơ cư dân (tất cả căn hộ), kèm mã căn hộ + username tài
    // khoản (nếu đã có) — dùng cho màn hình "Quản lý cư dân".
    public List<Resident> getAllResidents() {
        List<Resident> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT r.resident_id, r.apartment_id, a.apartment_code, r.full_name, "
                    + "       r.birth_date, r.gender, r.id_card, r.relationship, "
                    + "       r.account_id, acc.username AS account_username "
                    + "FROM Resident r "
                    + "JOIN Apartment a ON a.apartment_id = r.apartment_id "
                    + "LEFT JOIN Account acc ON acc.account_id = r.account_id "
                    + "ORDER BY a.apartment_code, r.full_name";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeAll(conn, ps, rs);
        }
        return list;
    }

    // 2. Hồ sơ cư dân CHƯA có tài khoản (account_id IS NULL) — dùng cho dropdown
    // "chọn cư dân để cấp tài khoản" ở Quản trị tài khoản.
    public List<Resident> getResidentsWithoutAccount() {
        List<Resident> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT r.resident_id, r.apartment_id, a.apartment_code, r.full_name, "
                    + "       r.birth_date, r.gender, r.id_card, r.relationship, "
                    + "       r.account_id, acc.username AS account_username "
                    + "FROM Resident r "
                    + "JOIN Apartment a ON a.apartment_id = r.apartment_id "
                    + "LEFT JOIN Account acc ON acc.account_id = r.account_id "
                    + "WHERE r.account_id IS NULL "
                    + "ORDER BY a.apartment_code, r.full_name";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeAll(conn, ps, rs);
        }
        return list;
    }

    // 3. Thêm 1 hồ sơ cư dân mới vào 1 căn hộ
    public boolean addResident(Resident r) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "INSERT INTO Resident (apartment_id, full_name, birth_date, gender, id_card, relationship) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, r.getApartmentId());
            ps.setString(2, r.getFullName());
            setNullableDate(ps, 3, r.getBirthDate());
            ps.setString(4, r.getGender());
            ps.setString(5, r.getIdCard());
            ps.setString(6, r.getRelationship());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            closeAll(conn, ps, null);
        }
    }

    // 4. Sửa hồ sơ cư dân (không đổi account_id ở đây — việc cấp/gỡ tài khoản
    // xử lý riêng qua provisionAccountForResident() để đảm bảo tính nhất quán).
    //
    // CHẶN đổi apartmentId nếu cư dân này ĐÃ có tài khoản (account_id khác null):
    // account_id đó đang được ApartmentOwner/ApartmentRental tham chiếu tới CĂN HỘ
    // CŨ. Nếu chỉ đổi Resident.apartment_id mà không cập nhật lại 2 bảng đó, hồ sơ
    // sẽ nói cư dân này ở căn hộ B trong khi quyền sở hữu/thuê thực tế (và do đó
    // hóa đơn, yêu cầu dịch vụ...) vẫn tính cho căn hộ A -- dữ liệu lệch nhau.
    // Muốn chuyển họ sang căn hộ khác: xóa/khóa tài khoản ở Quản trị tài khoản
    // trước, rồi cấp lại tài khoản mới gắn đúng căn hộ mới.
    public String updateResident(Resident r) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();

            String sqlCheck = "SELECT account_id, apartment_id FROM Resident WHERE resident_id = ?";
            ps = conn.prepareStatement(sqlCheck);
            ps.setInt(1, r.getResidentId());
            rs = ps.executeQuery();
            if (rs.next()) {
                Object accIdObj = rs.getObject("account_id");
                int oldApartmentId = rs.getInt("apartment_id");
                if (accIdObj != null && oldApartmentId != r.getApartmentId()) {
                    return "Cư dân này đã có tài khoản gắn với căn hộ hiện tại — không thể đổi sang "
                         + "căn hộ khác ở đây. Hãy xử lý tài khoản ở Quản trị tài khoản trước.";
                }
            }
            rs.close();
            ps.close();

            String sql = "UPDATE Resident SET apartment_id=?, full_name=?, birth_date=?, gender=?, id_card=?, relationship=? "
                       + "WHERE resident_id=?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, r.getApartmentId());
            ps.setString(2, r.getFullName());
            setNullableDate(ps, 3, r.getBirthDate());
            ps.setString(4, r.getGender());
            ps.setString(5, r.getIdCard());
            ps.setString(6, r.getRelationship());
            ps.setInt(7, r.getResidentId());
            boolean ok = ps.executeUpdate() > 0;
            return ok ? null : "Không tìm thấy hồ sơ cư dân để cập nhật.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Có lỗi xảy ra khi cập nhật hồ sơ.";
        } finally {
            closeAll(conn, ps, rs);
        }
    }

    // 5. Xóa hồ sơ cư dân — CHẶN nếu cư dân này đã có tài khoản (phải xử lý/xóa
    // tài khoản ở Quản trị tài khoản trước, tránh xóa "mồ côi" gây lệch dữ liệu
    // với ApartmentOwner/ApartmentRental đang tham chiếu tài khoản đó).
    public String deleteResident(int residentId) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sqlCheck = "SELECT account_id FROM Resident WHERE resident_id = ?";
            ps = conn.prepareStatement(sqlCheck);
            ps.setInt(1, residentId);
            rs = ps.executeQuery();
            if (rs.next() && rs.getObject("account_id") != null) {
                return "Cư dân này đã có tài khoản — hãy xóa/khóa tài khoản ở Quản trị tài khoản trước.";
            }
            rs.close();
            ps.close();

            String sqlDelete = "DELETE FROM Resident WHERE resident_id = ?";
            ps = conn.prepareStatement(sqlDelete);
            ps.setInt(1, residentId);
            boolean ok = ps.executeUpdate() > 0;
            return ok ? null : "Không tìm thấy cư dân để xóa.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Có lỗi xảy ra khi xóa.";
        } finally {
            closeAll(conn, ps, rs);
        }
    }

    // ============================================================
    // 6. CẤP TÀI KHOẢN DỰA TRÊN 1 HỒ SƠ CƯ DÂN CÓ SẴN (toàn bộ trong 1
    // transaction): tạo Account -> gán Resident.account_id -> tự động gán
    // làm chủ hộ (ApartmentOwner) hoặc người thuê (ApartmentRental) của
    // ĐÚNG căn hộ mà cư dân đó thuộc về.
    //
    // @param roleId 4 (Chủ căn hộ) hoặc 5 (Đại diện thuê)
    // @return null nếu thành công, hoặc thông báo lỗi cụ thể nếu thất bại
    // (toàn bộ transaction sẽ rollback, không tạo tài khoản dở dang).
    // ============================================================
    public String provisionAccountForResident(int residentId, String username, String password,
            String email, String phone, int roleId) {

        if (roleId != 4 && roleId != 5) {
            return "Chỉ áp dụng cho vai trò Chủ căn hộ hoặc Đại diện thuê.";
        }

        DBContext db = new DBContext();
        Connection conn = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);

            // 6.1 Lấy hồ sơ cư dân, đảm bảo tồn tại và CHƯA có tài khoản
            String fullName = null;
            int apartmentId = 0;
            String sqlResident = "SELECT full_name, apartment_id, account_id FROM Resident WHERE resident_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlResident)) {
                ps.setInt(1, residentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return "Không tìm thấy hồ sơ cư dân đã chọn.";
                    }
                    if (rs.getObject("account_id") != null) {
                        conn.rollback();
                        return "Cư dân này đã có tài khoản rồi.";
                    }
                    fullName = rs.getString("full_name");
                    apartmentId = rs.getInt("apartment_id");
                }
            }

            ApartmentDAO aptDao = new ApartmentDAO();

            // 6.2 Nếu cấp tài khoản Người thuê (role 5): căn hộ bắt buộc phải có
            // chủ hộ đang hiệu lực trước (ApartmentRental.owner_account_id NOT NULL)
            Integer ownerAccountId = aptDao.getActiveOwnerAccountId(conn, apartmentId);
            if (roleId == 5 && ownerAccountId == null) {
                conn.rollback();
                return "Căn hộ của cư dân này chưa có chủ hộ — hãy cấp tài khoản Chủ căn hộ trước.";
            }

            // 6.3 Tạo Account mới, lấy account_id vừa sinh ra
            int newAccountId;
            String sqlInsertAcc = "INSERT INTO Account (username, password, full_name, email, phone, role_id, is_active) "
                    + "VALUES (?, ?, ?, ?, ?, ?, 1)";
            try (PreparedStatement ps = conn.prepareStatement(sqlInsertAcc, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, fullName);
                ps.setString(4, email);
                ps.setString(5, phone);
                ps.setInt(6, roleId);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        conn.rollback();
                        return "Không thể tạo tài khoản (username có thể đã tồn tại).";
                    }
                    newAccountId = keys.getInt(1);
                }
            }

            // 6.4 Gán ngược account_id vừa tạo vào đúng hồ sơ cư dân
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Resident SET account_id = ? WHERE resident_id = ?")) {
                ps.setInt(1, newAccountId);
                ps.setInt(2, residentId);
                ps.executeUpdate();
            }

            // 6.5 Tự động gán tài khoản mới làm chủ hộ / người thuê của đúng căn hộ
            if (roleId == 4) {
                if (ownerAccountId != null) {
                    aptDao.endActiveOwnership(conn, apartmentId);
                }
                aptDao.insertApartmentOwner(conn, apartmentId, newAccountId);
            } else {
                Integer currentTenantId = aptDao.getActiveTenantAccountId(conn, apartmentId);
                if (currentTenantId != null) {
                    aptDao.endActiveRental(conn, apartmentId);
                }
                aptDao.insertApartmentRental(conn, apartmentId, ownerAccountId, newAccountId);
            }

            conn.commit();
            return null;

        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return "Có lỗi xảy ra trong quá trình tạo tài khoản.";
        } finally {
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // --- Helpers ---

    private Resident mapRow(ResultSet rs) throws Exception {
        Resident r = new Resident();
        r.setResidentId(rs.getInt("resident_id"));
        r.setApartmentId(rs.getInt("apartment_id"));
        r.setApartmentCode(rs.getString("apartment_code"));
        r.setFullName(rs.getString("full_name"));
        java.sql.Date bd = rs.getDate("birth_date");
        r.setBirthDate(bd != null ? bd.toString() : null); // yyyy-MM-dd, khớp <input type="date">
        r.setGender(rs.getString("gender"));
        r.setIdCard(rs.getString("id_card"));
        r.setRelationship(rs.getString("relationship"));
        int accId = rs.getInt("account_id");
        r.setAccountId(rs.wasNull() ? null : accId);
        r.setAccountUsername(rs.getString("account_username"));
        return r;
    }

    private void setNullableDate(PreparedStatement ps, int index, String yyyyMmDd) throws Exception {
        if (yyyyMmDd == null || yyyyMmDd.trim().isEmpty()) {
            ps.setNull(index, java.sql.Types.DATE);
        } else {
            ps.setDate(index, java.sql.Date.valueOf(yyyyMmDd));
        }
    }

    private void closeAll(Connection conn, PreparedStatement ps, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (Exception e) {}
        try { if (ps != null) ps.close(); } catch (Exception e) {}
        try { if (conn != null) conn.close(); } catch (Exception e) {}
    }
}
