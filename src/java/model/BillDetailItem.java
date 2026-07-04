package model;

/**
 * Một dòng chi tiết dịch vụ trong hóa đơn (ứng với 1 dòng bảng BillDetail,
 * join với ServiceType để lấy tên dịch vụ).
 */
public class BillDetailItem {
    private int detailId;
    private String serviceName;
    private String unit;
    private double quantity;
    private double unitPrice;
    private double amount;
    private String note;

    public BillDetailItem() {}

    public int getDetailId() { return detailId; }
    public void setDetailId(int detailId) { this.detailId = detailId; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
