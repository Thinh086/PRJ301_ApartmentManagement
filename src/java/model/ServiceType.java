/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Một loại dịch vụ hàng tháng (ứng với 1 dòng bảng ServiceType).
 * VD: Phí quản lý, Nước, Trông xe máy, Trông ô tô, Điện sinh hoạt.
 * unitPrice là đơn giá MẶC ĐỊNH — khi lập hóa đơn, nhân viên vẫn có thể
 * nhập lại đơn giá khác cho từng dòng chi tiết nếu cần (VD: giá điện bậc thang).
 */
public class ServiceType {
    private int serviceTypeId;
    private String serviceName;
    private String unit;
    private double unitPrice;

    public ServiceType() {}

    public int getServiceTypeId() { return serviceTypeId; }
    public void setServiceTypeId(int serviceTypeId) { this.serviceTypeId = serviceTypeId; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
}
