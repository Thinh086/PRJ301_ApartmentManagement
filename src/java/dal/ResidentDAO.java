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
}
