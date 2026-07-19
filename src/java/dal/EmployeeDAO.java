package dal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.Request;
import model.User;

public class EmployeeDAO {

    // Lấy danh sách công việc ĐÃ ĐƯỢC GÁN cho một nhân viên cụ thể
    public List<Request> getTasksByEmployee(int employeeId) {
        List<Request> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT r.request_id, r.apartment_id, r.account_id, r.request_type, "
                    + " r.title, r.description, r.status, r.created_at, "
                    + " a.apartment_code, ac.full_name AS requester_name, "
                    + " (SELECT TOP 1 p.description + ' (' + CONVERT(VARCHAR, p.updated_at, 103) + ')' "
                    + "  FROM RequestProgress p WHERE p.request_id = r.request_id ORDER BY p.updated_at DESC) AS latest_progress, "
                    + " (SELECT TOP 1 CONVERT(VARCHAR, p.updated_at, 120) "
                    + "  FROM RequestProgress p WHERE p.request_id = r.request_id ORDER BY p.updated_at DESC) AS latest_progress_time "
                    + "FROM ServiceRequest r "
                    + "JOIN Apartment a ON a.apartment_id = r.apartment_id "
                    + "JOIN Account ac ON ac.account_id = r.account_id "
                    + "JOIN RequestAssignment ra ON ra.request_id = r.request_id AND ra.assigned_to = ? "
                    + "ORDER BY "
                    + " CASE r.status "
                    + "  WHEN N'Đang xử lý' THEN 1 "
                    + "  WHEN N'Đã duyệt' THEN 2 "
                    + "  WHEN N'Chờ duyệt' THEN 3 "
                    + "  ELSE 4 "
                    + " END, "
                    + " r.created_at DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, employeeId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRequestRow(rs, true));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeAll(conn, ps, rs);
        }
        return list;
    }

    // MỚI: Lấy danh sách công việc ĐÃ ĐƯỢC BAN QUẢN LÝ DUYỆT nhưng CHƯA CÓ AI NHẬN
    // (dùng cho tính năng nhân viên chủ động tự nhận việc).
    // LƯU Ý: trong app này, "Duyệt & gán" ở ManageRequestServlet ghi thẳng status =
    // 'Đang xử lý' (không có bước trung gian ghi 'Đã duyệt' — giá trị đó chỉ còn sót
    // lại trong ORDER BY của getTasksByEmployee() phía trên, không bao giờ thực sự
    // được insert), nên ở đây lọc đúng theo 'Đang xử lý'.
    public List<Request> getUnassignedTasks() {
        List<Request> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT r.request_id, r.apartment_id, r.account_id, r.request_type, "
                    + " r.title, r.description, r.status, r.created_at, "
                    + " a.apartment_code, ac.full_name AS requester_name "
                    + "FROM ServiceRequest r "
                    + "JOIN Apartment a ON a.apartment_id = r.apartment_id "
                    + "JOIN Account ac ON ac.account_id = r.account_id "
                    + "WHERE r.status = N'Đang xử lý' "
                    + "  AND NOT EXISTS (SELECT 1 FROM RequestAssignment ra WHERE ra.request_id = r.request_id) "
                    + "ORDER BY r.created_at ASC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRequestRow(rs, false));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeAll(conn, ps, rs);
        }
        return list;
    }

    // MỚI: Nhân viên tự nhận một việc chưa ai nhận.
    // Dùng INSERT ... WHERE NOT EXISTS để đảm bảo chỉ 1 người nhận được nếu 2 người bấm cùng lúc.
    public boolean claimTask(int requestId, int employeeId) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement psInsertAssign = null;
        PreparedStatement psInsertProgress = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);

            String sqlClaim = "INSERT INTO RequestAssignment (request_id, assigned_by, assigned_to, note) "
                    + "SELECT ?, ?, ?, N'Nhân viên tự nhận việc' "
                    + "WHERE NOT EXISTS (SELECT 1 FROM RequestAssignment WHERE request_id = ?)";
            psInsertAssign = conn.prepareStatement(sqlClaim);
            psInsertAssign.setInt(1, requestId);
            psInsertAssign.setInt(2, employeeId); // assigned_by = chính nhân viên đó (tự nhận)
            psInsertAssign.setInt(3, employeeId); // assigned_to = chính nhân viên đó
            psInsertAssign.setInt(4, requestId);
            int affected = psInsertAssign.executeUpdate();

            if (affected == 0) {
                // Đã có người khác nhận việc này trước rồi (race condition) -> huỷ, báo thất bại
                conn.rollback();
                return false;
            }

            String sqlProgress = "INSERT INTO RequestProgress (request_id, account_id, status, description) "
                    + "VALUES (?, ?, N'Đang xử lý', N'Nhân viên đã chủ động nhận xử lý yêu cầu này')";
            psInsertProgress = conn.prepareStatement(sqlProgress);
            psInsertProgress.setInt(1, requestId);
            psInsertProgress.setInt(2, employeeId);
            psInsertProgress.executeUpdate();

            conn.commit();
            return true;
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (psInsertAssign != null) psInsertAssign.close();
                if (psInsertProgress != null) psInsertProgress.close();
                if (conn != null) conn.close();
            } catch (Exception e) {}
        }
    }

    // Lấy danh sách tất cả nhân viên (role_id = 3) -- dùng cho dropdown gán việc bên Ban quản lý
    public List<User> getAllEmployees() {
        List<User> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT account_id, full_name FROM Account WHERE role_id = 3 AND is_active = 1";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                User emp = new User();
                emp.setAccountId(rs.getInt("account_id"));
                emp.setFullName(rs.getString("full_name"));
                list.add(emp);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeAll(conn, ps, rs);
        }
        return list;
    }

    // Cập nhật trạng thái yêu cầu và thêm bản ghi tiến độ (nhân viên cập nhật việc đang làm).
    // CHỈ cho phép nếu chính nhân viên này đang là người được gán (assigned_to) yêu
    // cầu đó — tránh trường hợp 1 nhân viên sửa tiến độ của việc người khác đang xử lý
    // (trước đây không kiểm tra, ai cũng POST được requestId bất kỳ).
    public boolean updateTaskProgress(int requestId, int employeeId, String newStatus, String description) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement psCheckOwner = null;
        PreparedStatement psUpdateReq = null;
        PreparedStatement psInsertProgress = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);

            String sqlCheckOwner = "SELECT 1 FROM RequestAssignment WHERE request_id = ? AND assigned_to = ?";
            psCheckOwner = conn.prepareStatement(sqlCheckOwner);
            psCheckOwner.setInt(1, requestId);
            psCheckOwner.setInt(2, employeeId);
            rs = psCheckOwner.executeQuery();
            if (!rs.next()) {
                // Yêu cầu này không được gán cho nhân viên đang thao tác -> từ chối
                conn.rollback();
                return false;
            }

            String sqlUpdateReq = "UPDATE ServiceRequest SET status = ? WHERE request_id = ?";
            psUpdateReq = conn.prepareStatement(sqlUpdateReq);
            psUpdateReq.setString(1, newStatus);
            psUpdateReq.setInt(2, requestId);
            psUpdateReq.executeUpdate();

            String sqlInsertProgress = "INSERT INTO RequestProgress (request_id, account_id, status, description) VALUES (?, ?, ?, ?)";
            psInsertProgress = conn.prepareStatement(sqlInsertProgress);
            psInsertProgress.setInt(1, requestId);
            psInsertProgress.setInt(2, employeeId);
            psInsertProgress.setString(3, newStatus);
            psInsertProgress.setString(4, description);
            psInsertProgress.executeUpdate();

            conn.commit();
            return true;
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (rs != null) rs.close();
                if (psCheckOwner != null) psCheckOwner.close();
                if (psUpdateReq != null) psUpdateReq.close();
                if (psInsertProgress != null) psInsertProgress.close();
                if (conn != null) conn.close();
            } catch (Exception e) {}
        }
    }

    private Request mapRequestRow(ResultSet rs, boolean withProgress) throws Exception {
        Request req = new Request();
        req.setRequestId(rs.getInt("request_id"));
        req.setApartmentId(rs.getInt("apartment_id"));
        req.setAccountId(rs.getInt("account_id"));
        req.setRequestType(rs.getString("request_type"));
        req.setTitle(rs.getString("title"));
        req.setDescription(rs.getString("description"));
        req.setStatus(rs.getString("status"));
        req.setCreatedAt(rs.getString("created_at"));
        req.setApartmentCode(rs.getString("apartment_code"));
        req.setRequesterName(rs.getString("requester_name"));
        if (withProgress) {
            req.setLatestProgress(rs.getString("latest_progress"));
            req.setLatestProgressTime(rs.getString("latest_progress_time"));
        }
        return req;
    }

    private void closeAll(Connection conn, PreparedStatement ps, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (Exception e) {}
        try { if (ps != null) ps.close(); } catch (Exception e) {}
        try { if (conn != null) conn.close(); } catch (Exception e) {}
    }
}
