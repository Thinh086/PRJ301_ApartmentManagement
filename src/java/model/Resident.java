/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Hồ sơ 1 người thực tế đang sinh sống trong 1 căn hộ — có thể CÓ hoặc
 * KHÔNG có tài khoản đăng nhập đi kèm (accountId null = chưa có tài khoản,
 * ví dụ trẻ em, người già sống cùng nhưng không cần truy cập hệ thống).
 *
 * Khi accountId khác null, đây là người đại diện (chủ hộ / người thuê) đã
 * được cấp tài khoản DỰA TRÊN đúng hồ sơ cư dân này (xem
 * dal.ResidentProfileDAO.provisionAccountForResident) — nên chắc chắn tài
 * khoản đó gắn đúng với căn hộ mà người này thuộc về, không bị nhầm lẫn
 * giữa 2 người trùng tên.
 */
public class Resident {
    private int residentId;
    private int apartmentId;
    private String apartmentCode; // chỉ để hiển thị, không lưu vào bảng Resident
    private String fullName;
    private String birthDate;     // định dạng yyyy-MM-dd (khớp <input type="date">)
    private String gender;
    private String idCard;
    private String relationship;  // VD: "Chủ hộ", "Vợ/Chồng", "Con", "Người thuê", "Khác"

    private Integer accountId;      // null nếu cư dân này chưa có tài khoản
    private String accountUsername; // chỉ để hiển thị khi đã có tài khoản

    public Resident() {}

    public int getResidentId() { return residentId; }
    public void setResidentId(int residentId) { this.residentId = residentId; }

    public int getApartmentId() { return apartmentId; }
    public void setApartmentId(int apartmentId) { this.apartmentId = apartmentId; }

    public String getApartmentCode() { return apartmentCode; }
    public void setApartmentCode(String apartmentCode) { this.apartmentCode = apartmentCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getBirthDate() { return birthDate; }
    public void setBirthDate(String birthDate) { this.birthDate = birthDate; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }

    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }

    public Integer getAccountId() { return accountId; }
    public void setAccountId(Integer accountId) { this.accountId = accountId; }

    public String getAccountUsername() { return accountUsername; }
    public void setAccountUsername(String accountUsername) { this.accountUsername = accountUsername; }
}
