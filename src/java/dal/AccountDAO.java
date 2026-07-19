/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import model.User;

/**
 * DAO thao tác với bảng Account: đăng nhập, và CRUD tài khoản cho Admin.
 * Quy ước role_id (khớp bảng Roles): 1 = Admin, 2 = QuanLy (Ban quản lý),
 * 3 = NhanVien (Nhân viên), 4 = ChuCanHo (Chủ căn hộ), 5 = DaiDienThue (Đại diện thuê).
 * Cả role 4 và 5 đều là "Cư dân" theo nghĩa nghiệp vụ (được vào ResidentServlet).
 */
public class AccountDAO {

    public static String mapRoleName(int roleId) {
        switch (roleId) {
            case 1: return "Admin";
            case 2: return "Ban quản lý";
            case 3: return "Nhân viên";
            case 4: return "Chủ căn hộ";
            case 5: return "Đại diện thuê";
            default: return "Không xác định";
        }
    }

    // 1. Kiểm tra đăng nhập
    public User checkLogin(String username, String password) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT account_id, username, password, full_name, email, phone, role_id, is_active, created_at "
                    + "FROM Account WHERE username = ? AND password = ? AND is_active = 1";
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeAll(conn, ps, rs);
        }
        return null;
    }

    // 2. Lấy toàn bộ tài khoản (trang quản trị Admin)
    public List<User> getAllAccounts() {
        List<User> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT account_id, username, password, full_name, email, phone, role_id, is_active, created_at "
                    + "FROM Account ORDER BY role_id, account_id";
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

    // 3. Thêm tài khoản mới
    public boolean insertAccount(User u) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "INSERT INTO Account (username, password, full_name, email, phone, role_id, is_active) "
                    + "VALUES (?, ?, ?, ?, ?, ?, 1)";
            ps = conn.prepareStatement(sql);
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getFullName());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getPhone());
            ps.setInt(6, u.getRoleId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            closeAll(conn, ps, null);
        }
    }

    // 4. Cập nhật tài khoản (bỏ trống ô mật khẩu trên form nếu không muốn đổi)
    public boolean updateAccount(User u) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql;
            boolean changePassword = u.getPassword() != null && !u.getPassword().trim().isEmpty();

            if (changePassword) {
                sql = "UPDATE Account SET full_name=?, email=?, phone=?, role_id=?, password=? WHERE account_id=?";
            } else {
                sql = "UPDATE Account SET full_name=?, email=?, phone=?, role_id=? WHERE account_id=?";
            }
            ps = conn.prepareStatement(sql);
            ps.setString(1, u.getFullName());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPhone());
            ps.setInt(4, u.getRoleId());
            if (changePassword) {
                ps.setString(5, u.getPassword());
                ps.setInt(6, u.getAccountId());
            } else {
                ps.setInt(5, u.getAccountId());
            }
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            closeAll(conn, ps, null);
        }
    }

    // 4.1 Kiểm tra nhanh tài khoản còn đang hoạt động (is_active) hay không.
    // Dùng để re-check session đã đăng nhập trước đó (LoginServlet, AuthFilter),
    // vì is_active có thể bị Admin đổi SAU KHI người dùng đã có session.
    public boolean isActive(int accountId) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT is_active FROM Account WHERE account_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, accountId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getBoolean("is_active");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeAll(conn, ps, rs);
        }
        return false; // không tìm thấy tài khoản -> coi như không còn hiệu lực
    }

    // 5.0 Lấy 1 tài khoản theo id (dùng để kiểm tra trước khi khóa)
    public User getAccountById(int accountId) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT account_id, username, password, full_name, email, phone, role_id, is_active, created_at "
                    + "FROM Account WHERE account_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, accountId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeAll(conn, ps, rs);
        }
        return null;
    }

    // 5.1 Đếm số tài khoản Admin (role_id = 1) đang hoạt động
    public int countActiveAdmins() {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT COUNT(*) FROM Account WHERE role_id = 1 AND is_active = 1";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeAll(conn, ps, rs);
        }
        return 0;
    }

    // 5.2 Khóa / Mở khóa tài khoản (an toàn hơn xóa cứng vì không phá dữ liệu liên quan)
    public boolean toggleActive(int accountId, boolean active) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "UPDATE Account SET is_active = ? WHERE account_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setBoolean(1, active);
            ps.setInt(2, accountId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            closeAll(conn, ps, null);
        }
    }

    // 6. Xóa tài khoản (chỉ nên dùng cho tài khoản chưa phát sinh dữ liệu liên quan)
    public boolean deleteAccount(int accountId) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "DELETE FROM Account WHERE account_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, accountId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            closeAll(conn, ps, null);
        }
    }

    // 2b. Lấy tài khoản theo đúng 1 vai trò (VD: role_id=4 Chủ căn hộ, role_id=5
    // Người thuê) — dùng cho dropdown gán chủ hộ/người thuê ở "Quản lý căn hộ",
    // để chọn ĐÚNG tài khoản đã tồn tại thay vì gõ tên tự do tạo trùng tài khoản.
    public List<User> getAccountsByRole(int roleId) {
        List<User> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT account_id, username, password, full_name, email, phone, role_id, is_active, created_at "
                    + "FROM Account WHERE role_id = ? AND is_active = 1 ORDER BY full_name";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, roleId);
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

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setAccountId(rs.getInt("account_id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRoleId(rs.getInt("role_id"));
        u.setRoleName(mapRoleName(rs.getInt("role_id")));
        u.setActive(rs.getBoolean("is_active"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            u.setCreatedAt(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(createdAt));
        }
        return u;
    }

    private void closeAll(Connection conn, PreparedStatement ps, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (Exception e) {}
        try { if (ps != null) ps.close(); } catch (Exception e) {}
        try { if (conn != null) conn.close(); } catch (Exception e) {}
    }
}


