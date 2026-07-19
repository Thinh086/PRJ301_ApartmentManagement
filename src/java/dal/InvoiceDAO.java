package dal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Apartment;
import model.BillDetailItem;
import model.Invoice;
import model.ServiceType;

/**
 * DAO cho module "Quản lý hóa đơn" (CHỈ Admin / Ban quản lý):
 * tạo hóa đơn tháng cho từng căn hộ, thêm chi tiết dịch vụ, đánh dấu đã
 * thanh toán. Hóa đơn tạo ra ở đây sẽ tự động "được gửi" tới đúng người
 * đang gắn với căn hộ đó (chủ hộ hoặc người đại diện thuê) vì Cư dân xem
 * hóa đơn của mình thông qua ResidentDAO.getInvoicesByApartment(apartmentId)
 * — chỉ cần đúng apartment_id là cư dân tương ứng sẽ thấy ngay trên Dashboard.
 */
public class InvoiceDAO {

    // 1. Danh sách căn hộ để chọn khi lập hóa đơn (kèm tên người sẽ nhận hóa đơn)
    public List<Apartment> getApartmentsForBilling() {
        List<Apartment> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT a.apartment_id AS id, a.apartment_code AS room_number, "
                    + "       o_acc.full_name AS owner_name, "
                    + "       r_acc.full_name AS tenant_name "
                    + "FROM Apartment a "
                    + "LEFT JOIN ApartmentOwner ao ON a.apartment_id = ao.apartment_id AND ao.end_date IS NULL "
                    + "LEFT JOIN Account o_acc ON ao.account_id = o_acc.account_id "
                    + "LEFT JOIN ApartmentRental ar ON a.apartment_id = ar.apartment_id AND ar.end_date IS NULL "
                    + "LEFT JOIN Account r_acc ON ar.tenant_account_id = r_acc.account_id "
                    + "ORDER BY a.apartment_code";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Apartment apt = new Apartment();
                apt.setId(rs.getInt("id"));
                apt.setRoomNumber(rs.getString("room_number"));
                apt.setOwnerName(rs.getString("owner_name") != null ? rs.getString("owner_name") : "Chưa có");
                apt.setTenantName(rs.getString("tenant_name") != null ? rs.getString("tenant_name") : "Trống");
                list.add(apt);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return list;
    }

    // 2. Danh sách loại dịch vụ (để chọn khi thêm dòng chi tiết vào hóa đơn)
    public List<ServiceType> getAllServiceTypes() {
        List<ServiceType> list = new ArrayList<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT service_type_id, service_name, unit, unit_price FROM ServiceType ORDER BY service_name";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                ServiceType st = new ServiceType();
                st.setServiceTypeId(rs.getInt("service_type_id"));
                st.setServiceName(rs.getString("service_name"));
                st.setUnit(rs.getString("unit"));
                st.setUnitPrice(rs.getDouble("unit_price"));
                list.add(st);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return list;
    }

    // 3. Toàn bộ hóa đơn của TẤT CẢ căn hộ (dùng cho màn hình quản lý),
    // kèm mã căn hộ và tên người sẽ nhận hóa đơn (ưu tiên người thuê nếu có, không thì chủ hộ)
    public List<Invoice> getAllInvoices() {
        Map<Integer, Invoice> billMap = new LinkedHashMap<>();
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT b.bill_id, b.apartment_id, b.bill_month, b.bill_year, "
                    + "       b.total_amount, b.is_paid, a.apartment_code, "
                    + "       o_acc.full_name AS owner_name, r_acc.full_name AS tenant_name, "
                    + "       d.detail_id, d.quantity, d.unit_price, d.amount, d.note, "
                    + "       st.service_name, st.unit "
                    + "FROM MonthlyBill b "
                    + "JOIN Apartment a ON a.apartment_id = b.apartment_id "
                    + "LEFT JOIN ApartmentOwner ao ON a.apartment_id = ao.apartment_id AND ao.end_date IS NULL "
                    + "LEFT JOIN Account o_acc ON ao.account_id = o_acc.account_id "
                    + "LEFT JOIN ApartmentRental ar ON a.apartment_id = ar.apartment_id AND ar.end_date IS NULL "
                    + "LEFT JOIN Account r_acc ON ar.tenant_account_id = r_acc.account_id "
                    + "LEFT JOIN BillDetail d ON d.bill_id = b.bill_id "
                    + "LEFT JOIN ServiceType st ON st.service_type_id = d.service_type_id "
                    + "ORDER BY b.bill_year DESC, b.bill_month DESC, b.bill_id DESC, d.detail_id ASC";
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                int billId = rs.getInt("bill_id");
                Invoice inv = billMap.get(billId);
                if (inv == null) {
                    inv = new Invoice();
                    inv.setBillId(billId);
                    inv.setApartmentId(rs.getInt("apartment_id"));
                    inv.setApartmentCode(rs.getString("apartment_code"));
                    inv.setBillMonth(rs.getInt("bill_month"));
                    inv.setBillYear(rs.getInt("bill_year"));
                    inv.setTotalAmount(rs.getDouble("total_amount"));
                    inv.setPaid(rs.getBoolean("is_paid"));

                    String tenantName = rs.getString("tenant_name");
                    String ownerName = rs.getString("owner_name");
                    if (tenantName != null) {
                        inv.setRecipientName(tenantName);
                        inv.setRecipientRole("Người thuê");
                    } else if (ownerName != null) {
                        inv.setRecipientName(ownerName);
                        inv.setRecipientRole("Chủ hộ");
                    } else {
                        inv.setRecipientName("Chưa có người nhận");
                        inv.setRecipientRole("--");
                    }
                    billMap.put(billId, inv);
                }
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

    // 4. Kiểm tra căn hộ này đã có hóa đơn cho đúng tháng/năm đó chưa (tránh tạo trùng)
    public boolean billExists(int apartmentId, int month, int year) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = db.getConnection();
            String sql = "SELECT COUNT(*) FROM MonthlyBill WHERE apartment_id = ? AND bill_month = ? AND bill_year = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, apartmentId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return false;
    }

    // 5. Tạo hóa đơn tháng mới cho 1 căn hộ (chính là hành động "gửi hóa đơn" tới
    // căn hộ đó — cư dân tương ứng, dù là chủ hộ hay người đại diện thuê, sẽ thấy
    // ngay trên Dashboard cư dân của họ). Trả về bill_id vừa tạo, hoặc -1 nếu lỗi/trùng.
    public int createInvoice(int apartmentId, int month, int year) {
        if (billExists(apartmentId, month, year)) {
            return -1; // Đã có hóa đơn tháng này cho căn hộ -> không tạo trùng
        }
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet keys = null;
        try {
            conn = db.getConnection();
            String sql = "INSERT INTO MonthlyBill (apartment_id, bill_month, bill_year, total_amount, is_paid) "
                    + "VALUES (?, ?, ?, 0, 0)";
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, apartmentId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ps.executeUpdate();
            keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (keys != null) keys.close(); if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
        return -1;
    }

    // 6. Thêm 1 dòng chi tiết dịch vụ vào hóa đơn, sau đó cộng lại total_amount.
    // KHÔNG insert cột amount vì đó là Computed Column (SQL Server tự tính = quantity * unit_price).
    public boolean addBillDetail(int billId, int serviceTypeId, double quantity, double unitPrice, String note) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "INSERT INTO BillDetail (bill_id, service_type_id, quantity, unit_price, note) "
                    + "VALUES (?, ?, ?, ?, ?)";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, billId);
            ps.setInt(2, serviceTypeId);
            ps.setDouble(3, quantity);
            ps.setDouble(4, unitPrice);
            ps.setString(5, note);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                recalcTotal(conn, billId);
            }
            return ok;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // 7. Xóa 1 dòng chi tiết dịch vụ khỏi hóa đơn rồi tính lại tổng tiền
    public boolean deleteBillDetail(int detailId, int billId) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "DELETE FROM BillDetail WHERE detail_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setInt(1, detailId);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                recalcTotal(conn, billId);
            }
            return ok;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // 8. Đánh dấu hóa đơn đã thanh toán / chưa thanh toán
    public boolean setPaidStatus(int billId, boolean paid) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = db.getConnection();
            String sql = "UPDATE MonthlyBill SET is_paid = ? WHERE bill_id = ?";
            ps = conn.prepareStatement(sql);
            ps.setBoolean(1, paid);
            ps.setInt(2, billId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (ps != null) ps.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // 9. Xóa toàn bộ hóa đơn (và chi tiết liên quan). Chỉ nên cho Admin/BQL gọi
    // (kiểm tra quyền ở Servlet), vì đây là thao tác không thể hoàn tác.
    public boolean deleteInvoice(int billId) {
        DBContext db = new DBContext();
        Connection conn = null;
        PreparedStatement psDetail = null;
        PreparedStatement psBill = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);
            psDetail = conn.prepareStatement("DELETE FROM BillDetail WHERE bill_id = ?");
            psDetail.setInt(1, billId);
            psDetail.executeUpdate();

            psBill = conn.prepareStatement("DELETE FROM MonthlyBill WHERE bill_id = ?");
            psBill.setInt(1, billId);
            boolean ok = psBill.executeUpdate() > 0;

            conn.commit();
            return ok;
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            try { if (psDetail != null) psDetail.close(); if (psBill != null) psBill.close(); if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    // Helper dùng chung connection đang mở để tính lại total_amount sau khi
    // thêm/xóa chi tiết, tránh mở thêm 1 connection mới không cần thiết.
    private void recalcTotal(Connection conn, int billId) throws Exception {
        String sql = "UPDATE MonthlyBill SET total_amount = "
                + "(SELECT ISNULL(SUM(amount), 0) FROM BillDetail WHERE bill_id = ?) "
                + "WHERE bill_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, billId);
            ps.setInt(2, billId);
            ps.executeUpdate();
        }
    }
}
