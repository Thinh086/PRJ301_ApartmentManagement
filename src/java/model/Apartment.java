/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class Apartment {
    private int id;
    private String roomNumber;
    private String ownerName;
    private String tenantName;
    private String membersList;

    // account_id thật của chủ hộ / người thuê đang hiệu lực (null nếu chưa gán) —
    // dùng để chọn đúng option trong dropdown ở form sửa, thay vì chỉ có tên hiển thị.
    private Integer ownerAccountId;
    private Integer tenantAccountId;

    // Tầng và diện tích (m2) — cột floor/area trong bảng Apartment.
    // Có thể null nếu chưa nhập khi thêm căn hộ.
    private Integer floor;
    private Double area;

    // Hàm khởi tạo không tham số (No-arg Constructor)
    public Apartment() {
    }

    // Hàm khởi tạo đầy đủ tham số (All-args Constructor)
    public Apartment(int id, String roomNumber, String ownerName, String tenantName, String membersList) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.ownerName = ownerName;
        this.tenantName = tenantName;
        this.membersList = membersList;
    }

    // --- CÁC HÀM GETTER VÀ SETTER ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public String getMembersList() {
        return membersList;
    }

    public void setMembersList(String membersList) {
        this.membersList = membersList;
    }

    public Integer getOwnerAccountId() {
        return ownerAccountId;
    }

    public void setOwnerAccountId(Integer ownerAccountId) {
        this.ownerAccountId = ownerAccountId;
    }

    public Integer getTenantAccountId() {
        return tenantAccountId;
    }

    public void setTenantAccountId(Integer tenantAccountId) {
        this.tenantAccountId = tenantAccountId;
    }

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public Double getArea() {
        return area;
    }

    public void setArea(Double area) {
        this.area = area;
    }

    // Hàm toString() hỗ trợ in ra dữ liệu khi cần kiểm tra nhanh (Dùng cho việc debug)
    @Override
    public String toString() {
        return "Apartment{" +
                "id=" + id +
                ", roomNumber='" + roomNumber + '\'' +
                ", ownerName='" + ownerName + '\'' +
                ", tenantName='" + tenantName + '\'' +
                ", membersList='" + membersList + '\'' +
                '}';
    }
}