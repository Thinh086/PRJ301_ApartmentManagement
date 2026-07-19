package util;

import java.util.regex.Pattern;

/**
 * Các hàm validate dùng chung cho toàn bộ servlet (server-side — không được
 * tin tưởng hoàn toàn vào validate phía client vì <input required>/pattern/min
 * đều có thể bị bypass bằng cách gửi POST thủ công, vd curl/Postman).
 *
 * Giới hạn độ dài lấy đúng theo cột trong apartment_management_db.sql, bao
 * gồm cả email (Account.email VARCHAR(100)).
 *
 * Quy ước trả về: null = hợp lệ; khác null = thông báo lỗi tiếng Việt để hiển
 * thị trực tiếp cho người dùng.
 */
public final class ValidationUtil {

    private ValidationUtil() {
    }

    // Số điện thoại di động VN: đúng 10 chữ số, bắt đầu bằng 0
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{9}$");

    // Email cơ bản: text@text.text — đủ chặt cho form nhập tay, không cần đúng RFC 5322 tuyệt đối
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    // Tên đăng nhập: chữ/số/gạch dưới, không khoảng trắng
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{4,50}$");

    // CCCD 12 số (mẫu mới) hoặc CMND 9 số (mẫu cũ)
    private static final Pattern ID_CARD_PATTERN = Pattern.compile("^\\d{9}(\\d{3})?$");

    // Biển số xe VN kiểu phổ biến: 2 số - 1-2 chữ (- hoặc .) 4-5 số, cho phép khoảng trắng/gạch nối
    private static final Pattern LICENSE_PLATE_PATTERN = Pattern.compile("^[0-9]{2}[A-Z]{1,2}[0-9]?[- .]?\\d{3,5}(\\.\\d{2})?$");

    // Chỉ chứa toàn chữ số (để phát hiện người dùng nhỡ tay gõ tên = số)
    private static final Pattern DIGITS_ONLY = Pattern.compile("^\\d+$");

    // ---------------------------------------------------------------------
    // Text / họ tên
    // ---------------------------------------------------------------------

    /**
     * Họ tên, tiêu đề, ghi chú dạng chữ nói chung: không được để trống, không
     * được là chuỗi chỉ toàn số (VD: "12345" không phải là tên người/căn hộ
     * hợp lệ), không vượt quá độ dài cột NVARCHAR tương ứng trong DB.
     */
    public static String validateName(String value, String fieldLabel, int maxLen) {
        if (value == null || value.trim().isEmpty()) {
            return fieldLabel + " không được để trống.";
        }
        String v = value.trim();
        if (DIGITS_ONLY.matcher(v).matches()) {
            return fieldLabel + " không được chỉ là số.";
        }
        if (v.length() > maxLen) {
            return fieldLabel + " không được vượt quá " + maxLen + " ký tự.";
        }
        return null;
    }

    /** Trường text tự do (mô tả, ghi chú...) — chỉ giới hạn độ dài, cho phép để trống nếu !required. */
    public static String validateFreeText(String value, String fieldLabel, int maxLen, boolean required) {
        if (value == null || value.trim().isEmpty()) {
            return required ? (fieldLabel + " không được để trống.") : null;
        }
        if (value.length() > maxLen) {
            return fieldLabel + " không được vượt quá " + maxLen + " ký tự.";
        }
        return null;
    }

    // ---------------------------------------------------------------------
    // Liên hệ
    // ---------------------------------------------------------------------

    /** Số điện thoại: đúng 10 chữ số. Cột DB là VARCHAR(20) nhưng SĐT VN thực tế luôn 10 số. */
    public static String validatePhone(String value, boolean required) {
        if (value == null || value.trim().isEmpty()) {
            return required ? "Số điện thoại không được để trống." : null;
        }
        if (!PHONE_PATTERN.matcher(value.trim()).matches()) {
            return "Số điện thoại phải gồm đúng 10 chữ số và bắt đầu bằng số 0.";
        }
        return null;
    }

    /**
     * Email: đúng định dạng, tối đa 100 ký tự — khớp đúng cột Account.email
     * VARCHAR(100) trong DB.
     */
    public static String validateEmail(String value, boolean required) {
        if (value == null || value.trim().isEmpty()) {
            return required ? "Email không được để trống." : null;
        }
        String v = value.trim();
        if (v.length() > 100) {
            return "Email không được vượt quá 100 ký tự.";
        }
        if (!EMAIL_PATTERN.matcher(v).matches()) {
            return "Email không đúng định dạng (VD: ten@vidu.com).";
        }
        return null;
    }

    // ---------------------------------------------------------------------
    // Tài khoản
    // ---------------------------------------------------------------------

    /** Username: 4-50 ký tự, chỉ gồm chữ/số/gạch dưới, khớp cột Account.username VARCHAR(50). */
    public static String validateUsername(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "Tên đăng nhập không được để trống.";
        }
        if (!USERNAME_PATTERN.matcher(value.trim()).matches()) {
            return "Tên đăng nhập phải từ 4-50 ký tự, chỉ gồm chữ cái, số và dấu gạch dưới, không dấu cách.";
        }
        return null;
    }

    /** Mật khẩu: tối thiểu 6 ký tự nếu có nhập (để trống khi sửa = không đổi mật khẩu). */
    public static String validatePassword(String value, boolean required) {
        if (value == null || value.isEmpty()) {
            return required ? "Mật khẩu không được để trống." : null;
        }
        if (value.length() < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự.";
        }
        if (value.length() > 255) {
            return "Mật khẩu không được vượt quá 255 ký tự.";
        }
        return null;
    }

    /** Số CCCD/CMND: 9 hoặc 12 chữ số. */
    public static String validateIdCard(String value, boolean required) {
        if (value == null || value.trim().isEmpty()) {
            return required ? "Số CCCD/CMND không được để trống." : null;
        }
        if (!ID_CARD_PATTERN.matcher(value.trim()).matches()) {
            return "Số CCCD/CMND phải gồm 9 hoặc 12 chữ số.";
        }
        return null;
    }

    // ---------------------------------------------------------------------
    // Số
    // ---------------------------------------------------------------------

    /** Số nguyên dương bắt buộc > 0 (VD: tầng, số lượng nhân sự...), trong khoảng [min, max] nếu chỉ định. */
    public static String validatePositiveInt(String raw, String fieldLabel, Integer min, Integer max) {
        if (raw == null || raw.trim().isEmpty()) {
            return null; // để trống coi như không nhập (dùng cho các trường không bắt buộc)
        }
        int val;
        try {
            val = Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fieldLabel + " phải là số nguyên hợp lệ.";
        }
        if (val < 0) {
            return fieldLabel + " không được là số âm.";
        }
        if (min != null && val < min) {
            return fieldLabel + " phải lớn hơn hoặc bằng " + min + ".";
        }
        if (max != null && val > max) {
            return fieldLabel + " phải nhỏ hơn hoặc bằng " + max + ".";
        }
        return null;
    }

    /** Số thực không âm, ví dụ diện tích, đơn giá (đơn giá 0 vẫn hợp lệ — dịch vụ miễn phí). */
    public static String validateNonNegativeDouble(String raw, String fieldLabel) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        double val;
        try {
            val = Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            return fieldLabel + " phải là số hợp lệ.";
        }
        if (val < 0) {
            return fieldLabel + " không được là số âm.";
        }
        return null;
    }

    /** Số thực bắt buộc dương (> 0), ví dụ số lượng dịch vụ tiêu thụ. */
    public static String validatePositiveDouble(String raw, String fieldLabel) {
        if (raw == null || raw.trim().isEmpty()) {
            return fieldLabel + " không được để trống.";
        }
        double val;
        try {
            val = Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            return fieldLabel + " phải là số hợp lệ.";
        }
        if (val <= 0) {
            return fieldLabel + " phải lớn hơn 0.";
        }
        return null;
    }

    // ---------------------------------------------------------------------
    // Khác
    // ---------------------------------------------------------------------

    /** Mã căn hộ: không rỗng, tối đa 20 ký tự (khớp Apartment.apartment_code NVARCHAR(20)). */
    public static String validateApartmentCode(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "Mã căn hộ không được để trống.";
        }
        String v = value.trim();
        if (v.length() > 20) {
            return "Mã căn hộ không được vượt quá 20 ký tự.";
        }
        if (DIGITS_ONLY.matcher(v).matches()) {
            return "Mã căn hộ không được chỉ là số (VD: A101, B205).";
        }
        return null;
    }

    /** Biển số xe: không bắt buộc, nhưng nếu có nhập phải đúng khuôn dạng và tối đa 20 ký tự. */
    public static String validateLicensePlate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null; // không bắt buộc — xe đạp thường không có biển số
        }
        String v = value.trim().toUpperCase();
        if (v.length() > 20) {
            return "Biển số xe không được vượt quá 20 ký tự.";
        }
        if (!LICENSE_PLATE_PATTERN.matcher(v).matches()) {
            return "Biển số xe không đúng định dạng (VD: 29A1-12345 hoặc 29H1-123.45).";
        }
        return null;
    }

    /** Kiểm tra giá trị nằm trong danh sách cho phép (dùng cho các trường dạng lựa chọn/enum). */
    public static String validateEnum(String value, String fieldLabel, String... allowed) {
        if (value == null) {
            return fieldLabel + " không hợp lệ.";
        }
        for (String a : allowed) {
            if (a.equals(value)) {
                return null;
            }
        }
        return fieldLabel + " không hợp lệ.";
    }
}
