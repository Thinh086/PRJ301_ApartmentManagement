package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Đại diện cho 1 hóa đơn hàng tháng (ứng với 1 dòng bảng MonthlyBill),
 * kèm danh sách chi tiết từng dịch vụ (BillDetail join ServiceType).
 */
public class Invoice {
    private int billId;
    private int apartmentId;
    private int billMonth;
    private int billYear;
    private double totalAmount;
    private boolean paid;
    private List<BillDetailItem> details = new ArrayList<>();

    public Invoice() {}

    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public int getApartmentId() { return apartmentId; }
    public void setApartmentId(int apartmentId) { this.apartmentId = apartmentId; }

    public int getBillMonth() { return billMonth; }
    public void setBillMonth(int billMonth) { this.billMonth = billMonth; }

    public int getBillYear() { return billYear; }
    public void setBillYear(int billYear) { this.billYear = billYear; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }

    public String getStatus() {
        return paid ? "Đã thanh toán" : "Chưa thanh toán";
    }

    public List<BillDetailItem> getDetails() { return details; }
    public void setDetails(List<BillDetailItem> details) { this.details = details; }
    public void addDetail(BillDetailItem item) { this.details.add(item); }

    // Hiển thị "Tháng MM/YYYY" cho gọn ở giao diện
    public String getMonthLabel() {
        return String.format("%02d/%d", billMonth, billYear);
    }
}
