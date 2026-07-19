/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.MoveRegistration;
import model.VehicleRegistration;

/**
 * DAO cho 2 bảng trước đây được thiết kế sẵn trong schema nhưng chưa từng
 * được code dùng tới: VehicleRegistration (đăng ký trông xe) và
 * MoveRegistration (đăng ký chuyển đồ vào/ra). Trước đây 2 chức năng này bị
 * gộp chung vào ServiceRequest (mất hết biển số xe, loại xe, giờ giấc...).
 */
public class RegistrationDAO {

    // ============================== VEHICLE ==============================

    // Cư dân đăng ký trông xe mới -> trạng thái mặc định 'Chờ duyệt'
    public boolean insertVehicleRegistration(int apartmentId, int accountId, String vehicleType, String licensePlate) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "INSERT INTO VehicleRegistration (apartment_id, account_id, vehicle_type, license_plate, start_date) "
                       + "VALUES (?, ?, ?, ?, GETDATE())";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, apartmentId);
            ps.setInt(2, accountId);
            ps.setString(3, vehicleType);
            ps.setString(4, licensePlate);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // Danh sách đăng ký xe của 1 căn hộ (cư dân xem trạng thái của chính mình)
    public List<VehicleRegistration> getVehicleRegistrationsByApartment(int apartmentId) {
        List<VehicleRegistration> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT reg_id, vehicle_type, license_plate, start_date, end_date, status "
                       + "FROM VehicleRegistration WHERE apartment_id = ? ORDER BY reg_id DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, apartmentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapVehicleRow(rs, false));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return list;
    }

    // Toàn bộ đăng ký xe (dùng cho Ban quản lý duyệt) — kèm mã căn hộ + tên người đăng ký
    public List<VehicleRegistration> getAllVehicleRegistrations() {
        List<VehicleRegistration> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT v.reg_id, v.apartment_id, a.apartment_code, v.account_id, ac.full_name, "
                       + "       v.vehicle_type, v.license_plate, v.start_date, v.end_date, v.status "
                       + "FROM VehicleRegistration v "
                       + "JOIN Apartment a ON a.apartment_id = v.apartment_id "
                       + "JOIN Account ac ON ac.account_id = v.account_id "
                       + "ORDER BY CASE WHEN v.status = N'Chờ duyệt' THEN 0 ELSE 1 END, v.reg_id DESC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapVehicleRow(rs, true));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return list;
    }

    private VehicleRegistration mapVehicleRow(ResultSet rs, boolean withJoinCols) throws Exception {
        VehicleRegistration v = new VehicleRegistration();
        v.setRegId(rs.getInt("reg_id"));
        v.setVehicleType(rs.getString("vehicle_type"));
        v.setLicensePlate(rs.getString("license_plate"));
        v.setStartDate(rs.getString("start_date"));
        v.setEndDate(rs.getString("end_date"));
        v.setStatus(rs.getString("status"));
        if (withJoinCols) {
            v.setApartmentId(rs.getInt("apartment_id"));
            v.setApartmentCode(rs.getString("apartment_code"));
            v.setAccountId(rs.getInt("account_id"));
            v.setRegistrantName(rs.getString("full_name"));
        }
        return v;
    }

    // Ban quản lý duyệt / từ chối đăng ký xe
    public boolean updateVehicleStatus(int regId, String status, int approverAccountId) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "UPDATE VehicleRegistration SET status = ?, approved_by = ?, approved_at = GETDATE() "
                       + "WHERE reg_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, approverAccountId);
            ps.setInt(3, regId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // Cư dân tự hủy đăng ký trông xe của chính mình (đặt end_date = hôm nay).
    // Điều kiện WHERE account_id = ? để 1 cư dân không thể hủy đăng ký của người khác
    // bằng cách sửa tay reg_id trên form; chỉ hủy được khi đang "Chờ duyệt" hoặc "Đã duyệt"
    // (đăng ký đã "Từ chối" hoặc đã "Đã hủy" trước đó thì không cần/không cho hủy lại).
    public boolean cancelVehicleRegistration(int regId, int accountId) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "UPDATE VehicleRegistration SET status = N'Đã hủy', end_date = GETDATE() "
                       + "WHERE reg_id = ? AND account_id = ? AND status IN (N'Chờ duyệt', N'Đã duyệt')";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, regId);
            ps.setInt(2, accountId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // ================================ MOVE ================================

    public boolean insertMoveRegistration(int apartmentId, int accountId, String moveType, String moveDate,
            String timeSlot, String description) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "INSERT INTO MoveRegistration (apartment_id, account_id, move_type, move_date, time_slot, description) "
                       + "VALUES (?, ?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, apartmentId);
            ps.setInt(2, accountId);
            ps.setString(3, moveType);
            ps.setString(4, moveDate);
            ps.setString(5, timeSlot);
            ps.setString(6, description);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    public List<MoveRegistration> getMoveRegistrationsByApartment(int apartmentId) {
        List<MoveRegistration> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT move_id, move_type, move_date, time_slot, description, status "
                       + "FROM MoveRegistration WHERE apartment_id = ? ORDER BY move_id DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, apartmentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapMoveRow(rs, false));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return list;
    }

    public List<MoveRegistration> getAllMoveRegistrations() {
        List<MoveRegistration> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT m.move_id, m.apartment_id, a.apartment_code, m.account_id, ac.full_name, "
                       + "       m.move_type, m.move_date, m.time_slot, m.description, m.status "
                       + "FROM MoveRegistration m "
                       + "JOIN Apartment a ON a.apartment_id = m.apartment_id "
                       + "JOIN Account ac ON ac.account_id = m.account_id "
                       + "ORDER BY CASE WHEN m.status = N'Chờ duyệt' THEN 0 ELSE 1 END, m.move_id DESC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapMoveRow(rs, true));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return list;
    }

    private MoveRegistration mapMoveRow(ResultSet rs, boolean withJoinCols) throws Exception {
        MoveRegistration m = new MoveRegistration();
        m.setMoveId(rs.getInt("move_id"));
        m.setMoveType(rs.getString("move_type"));
        m.setMoveDate(rs.getString("move_date"));
        m.setTimeSlot(rs.getString("time_slot"));
        m.setDescription(rs.getString("description"));
        m.setStatus(rs.getString("status"));
        if (withJoinCols) {
            m.setApartmentId(rs.getInt("apartment_id"));
            m.setApartmentCode(rs.getString("apartment_code"));
            m.setAccountId(rs.getInt("account_id"));
            m.setRegistrantName(rs.getString("full_name"));
        }
        return m;
    }

    public boolean updateMoveStatus(int moveId, String status, int approverAccountId) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "UPDATE MoveRegistration SET status = ?, approved_by = ?, approved_at = GETDATE() "
                       + "WHERE move_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, approverAccountId);
            ps.setInt(3, moveId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }
}
