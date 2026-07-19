package dal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.BillDetailItem;
import model.Invoice;
import model.Request;

public class ResidentDAO {

    // 0. MỚI: Tìm căn hộ mà tài khoản này đang là chủ hộ hoặc người thuê
    // (dùng để thay cho apartmentId giả lập trong session trước đây)
    public int getApartmentIdByAccount(int accountId) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT apartment_id FROM ApartmentOwner WHERE account_id = ? "
                    + "UNION "
                    + "SELECT apartment_id FROM ApartmentRental WHERE tenant_account_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, accountId);
            ps.setInt(2, accountId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("apartment_id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return 0;
    }

    // 1. Lấy danh sách hóa đơn (MonthlyBill) kèm chi tiết từng dịch vụ
    // (BillDetail join ServiceType) theo ID căn hộ của Cư dân
    public List<Invoice> getInvoicesByApartment(int apartmentId) {
        // Dùng Map để gom các dòng BillDetail về đúng hóa đơn (bill_id) của nó,
        // vẫn giữ đúng thứ tự mới nhất -> cũ nhất nhờ LinkedHashMap + ORDER BY trong SQL.
        Map<Integer, Invoice> billMap = new LinkedHashMap<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT b.bill_id, b.apartment_id, b.bill_month, b.bill_year, "
                    + " b.total_amount, b.is_paid, "
                    + " d.detail_id, d.quantity, d.unit_price, d.amount, d.note, "
                    + " st.service_name, st.unit "
                    + "FROM MonthlyBill b "
                    + "LEFT JOIN BillDetail d ON d.bill_id = b.bill_id "
                    + "LEFT JOIN ServiceType st ON st.service_type_id = d.service_type_id "
                    + "WHERE b.apartment_id = ? "
                    + "ORDER BY b.bill_year DESC, b.bill_month DESC, d.detail_id ASC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, apartmentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                int billId = rs.getInt("bill_id");
                Invoice inv = billMap.get(billId);
                if (inv == null) {
                    inv = new Invoice();
                    inv.setBillId(billId);
                    inv.setApartmentId(rs.getInt("apartment_id"));
                    inv.setBillMonth(rs.getInt("bill_month"));
                    inv.setBillYear(rs.getInt("bill_year"));
                    inv.setTotalAmount(rs.getDouble("total_amount"));
                    inv.setPaid(rs.getBoolean("is_paid"));
                    billMap.put(billId, inv);
                }
                // Nếu hóa đơn có ít nhất 1 dòng chi tiết thì thêm vào (LEFT JOIN nên có thể null)
                int detailId = rs.getInt("detail_id");
                if (!rs.wasNull()) {
                    BillDetailItem item = new BillDetailItem();
                    item.setDetailId(detailId);
                    item.setServiceName(rs.getString("service_name"));
                    item.setUnit(rs.getString("unit"));
                    item.setQuantity(rs.getDouble("quantity"));
                    item.setUnitPrice(rs.getDouble("unit_price"));
                    item.setAmount(rs.getDouble("amount"));
                    item.setNote(rs.getString("note"));
                    inv.addDetail(item);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return new ArrayList<>(billMap.values());
    }

    // 2. Hàm chèn yêu cầu trực tuyến của cư dân vào bảng ServiceRequest với trạng thái "Chờ duyệt"
    public boolean insertRequest(int apartmentId, int accountId, String requestType, String title, String description) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "INSERT INTO ServiceRequest (apartment_id, account_id, request_type, title, description, status, created_at) "
                    + "VALUES (?, ?, ?, ?, ?, N'Chờ duyệt', GETDATE())";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, apartmentId);
            ps.setInt(2, accountId);
            ps.setString(3, requestType);
            ps.setString(4, title);
            ps.setString(5, description);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // 3. Lấy tiến độ các yêu cầu SỬA CHỮA của CHÍNH căn hộ đang đăng nhập.
    // Luôn lọc theo apartmentId lấy từ getApartmentIdByAccount() nên cư dân
    // KHÔNG BAO GIỜ thấy tiến độ của căn hộ khác. Nếu chưa có yêu cầu nào,
    // hàm chỉ trả về danh sách rỗng (không phải lỗi) để trang hiển thị
    // trạng thái "chưa có yêu cầu" thay vì access denied.
    public List<Request> getMyRepairProgress(int apartmentId) {
        List<Request> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT r.request_id, r.request_type, r.title, r.description, "
                       + "       r.status, r.created_at, "
                       + "       emp.full_name AS employee_name, "
                       + "       (SELECT TOP 1 p.description "
                       + "        FROM RequestProgress p "
                       + "        WHERE p.request_id = r.request_id "
                       + "        ORDER BY p.updated_at DESC) AS latest_progress, "
                       + "       (SELECT TOP 1 CONVERT(VARCHAR(16), p.updated_at, 120) "
                       + "        FROM RequestProgress p "
                       + "        WHERE p.request_id = r.request_id "
                       + "        ORDER BY p.updated_at DESC) AS latest_progress_time "
                       + "FROM ServiceRequest r "
                       + "LEFT JOIN RequestAssignment ra ON ra.request_id = r.request_id "
                       + "LEFT JOIN Account emp ON emp.account_id = ra.assigned_to "
                       + "WHERE r.apartment_id = ? AND r.request_type = N'Sửa chữa' "
                       + "ORDER BY r.created_at DESC";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, apartmentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Request req = new Request();
                req.setRequestId(rs.getInt("request_id"));
                req.setApartmentId(apartmentId);
                req.setRequestType(rs.getString("request_type"));
                req.setTitle(rs.getString("title"));
                req.setDescription(rs.getString("description"));
                req.setStatus(rs.getString("status"));
                req.setCreatedAt(rs.getString("created_at"));

                String empName = rs.getString("employee_name");
                req.setAssignedEmployeeName(empName != null ? empName : "Chưa gán");

                req.setLatestProgress(rs.getString("latest_progress"));
                req.setLatestProgressTime(rs.getString("latest_progress_time"));
                list.add(req);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return list;
    }
}
