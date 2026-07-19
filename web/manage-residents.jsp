<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="model.Resident"%>
<%@page import="model.Apartment"%>
<!DOCTYPE html>
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>Quản Lý Cư Dân</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@tabler/icons-webfont@2.44.0/tabler-icons.min.css">
<link rel="stylesheet" href="shared.css">
<style>
    .layout { display: grid; grid-template-columns: 1fr 340px; gap: 20px; align-items: start; }
    .form-card { background: #fff; border-radius: 12px; border: 1px solid #e8ecf0; padding: 22px; position: sticky; top: 90px; }
    .form-card h3 { font-size: 14px; font-weight: 600; color: #1e3a5f; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid #f1f5f9; display: flex; align-items: center; gap: 8px; }
    .form-group { margin-bottom: 13px; }
    .form-group label { font-size: 12px; font-weight: 600; color: #475569; display: block; margin-bottom: 5px; }
    .form-group input, .form-group select {
        width: 100%; padding: 9px 12px; border: 1px solid #e2e8f0; border-radius: 7px;
        font-size: 13px; font-family: inherit; color: #1e293b; box-sizing: border-box;
    }
    .form-group input:focus, .form-group select:focus { border-color: #2563eb; outline: none; box-shadow: 0 0 0 3px rgba(37,99,235,0.08); }
    .btn-submit { width: 100%; padding: 11px; background: #2563eb; color: #fff; border: none; border-radius: 8px; font-size: 14px; font-weight: 600; cursor: pointer; display: flex; align-items: center; justify-content: center; gap: 8px; }
    .btn-submit:hover { background: #1d4ed8; }
    .action-cell { display: flex; gap: 6px; }
    .action-cell button { border: none; border-radius: 6px; padding: 5px 8px; font-size: 12px; cursor: pointer; }
    .btn-edit { background: #eff6ff; color: #2563eb; }
    .btn-del { background: #fee2e2; color: #dc2626; }
</style>
</head>
<body>
<div class="sidebar">
    <div class="sb-logo">
        <div class="sb-logo-icon"><i class="ti ti-building"></i></div>
        <div class="sb-logo-title">Quản Lý Chung Cư</div>
        <div class="sb-logo-sub">PRJ301 --- FPT University</div>
    </div>

    <div class="sb-section">Điều hướng</div>
    <a href="index.html" class="sb-item"><i class="ti ti-layout-dashboard"></i> Tổng quan</a>
    <a href="AdminServlet" class="sb-item"><i class="ti ti-shield-lock"></i> Quản trị tài khoản</a>
    <a href="ManageApartmentServlet" class="sb-item"><i class="ti ti-home"></i> Quản lý căn hộ</a>
    <a href="ManageResidentServlet" class="sb-item active"><i class="ti ti-users-group"></i> Quản lý cư dân</a>
    <a href="ManageInvoiceServlet" class="sb-item"><i class="ti ti-receipt-2"></i> Quản lý hóa đơn</a>
    <a href="ManageRequestServlet" class="sb-item"><i class="ti ti-clipboard-list"></i> Điều phối yêu cầu</a>
            <a href="ManageRegistrationServlet" class="sb-item"><i class="ti ti-car"></i> Đăng ký xe &amp; chuyển đồ</a>
    <a href="TrackProgressServlet" class="sb-item"><i class="ti ti-chart-line"></i> Theo dõi tiến độ</a>
    <a href="EmployeeTaskServlet" class="sb-item"><i class="ti ti-users"></i> Nhân viên</a>
    <a href="ResidentServlet" class="sb-item"><i class="ti ti-user"></i> Dashboard Cư Dân</a>

    <div class="sb-bottom">
        <div class="sb-user">
            <div class="sb-avatar"><%= (((model.User) session.getAttribute("user")) != null ? ((model.User) session.getAttribute("user")).getFullName() : "BQ").substring(0, 2).toUpperCase() %></div>
            <div>
                <div class="sb-uname"><%= ((model.User) session.getAttribute("user")) != null ? ((model.User) session.getAttribute("user")).getFullName() : "Ban Quản Lý" %></div>
                <div class="sb-urole">PRJ301 --- Nhóm 1</div>
            </div>
        </div>
        <a href="LogoutServlet" class="sb-item" style="margin-top:8px"><i class="ti ti-logout"></i> Đăng xuất</a>
    </div>
</div>

<div class="main">
    <div class="topbar">
        <div class="topbar-title"><i class="ti ti-users-group"></i> Quản lý cư dân</div>
        <div class="topbar-right">
            <a href="index.html" class="btn-topbar"><i class="ti ti-layout-dashboard"></i> Tổng quan</a>
        </div>
    </div>

    <div class="content">
        <% if (request.getAttribute("message") != null) { %>
            <div class="alert alert-success"><i class="ti ti-circle-check"></i> <%= request.getAttribute("message") %></div>
        <% } %>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-error"><i class="ti ti-alert-circle"></i> <%= request.getAttribute("error") %></div>
        <% } %>

        <%
            List<Resident> residentList = (List<Resident>) request.getAttribute("residentList");
            List<Apartment> apartmentList = (List<Apartment>) request.getAttribute("apartmentList");
            int total = residentList != null ? residentList.size() : 0;
            int withAccount = 0;
            if (residentList != null) {
                for (Resident r : residentList) {
                    if (r.getAccountId() != null) withAccount++;
                }
            }
        %>

        <div class="stats">
            <div class="stat-card">
                <div class="stat-top"><span class="stat-lbl">Tổng cư dân</span><div class="stat-icon icon-navy"><i class="ti ti-users"></i></div></div>
                <div class="stat-num"><%= total %></div>
            </div>
            <div class="stat-card">
                <div class="stat-top"><span class="stat-lbl">Đã có tài khoản</span><div class="stat-icon icon-green"><i class="ti ti-user-check"></i></div></div>
                <div class="stat-num"><%= withAccount %></div>
            </div>
            <div class="stat-card">
                <div class="stat-top"><span class="stat-lbl">Chưa có tài khoản</span><div class="stat-icon icon-amber"><i class="ti ti-user-question"></i></div></div>
                <div class="stat-num"><%= total - withAccount %></div>
            </div>
        </div>

        <div class="layout">
            <div class="card">
                <div class="card-header">
                    <div class="card-header-title"><i class="ti ti-list"></i> Danh sách cư dân</div>
                </div>
                <div class="table-wrap"><table>
                    <thead>
                        <tr>
                            <th style="width:70px">Căn hộ</th>
                            <th>Họ tên</th>
                            <th style="width:100px">Ngày sinh</th>
                            <th style="width:70px">Giới tính</th>
                            <th style="width:110px">CCCD</th>
                            <th style="width:100px">Quan hệ</th>
                            <th style="width:130px">Tài khoản</th>
                            <th style="width:100px">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% if (residentList != null && !residentList.isEmpty()) {
                            for (Resident r : residentList) {
                        %>
                        <tr>
                            <td><span class="apt-code"><%= r.getApartmentCode() %></span></td>
                            <td class="td-bold"><%= r.getFullName() %></td>
                            <td><%= r.getBirthDate() != null ? r.getBirthDate() : "—" %></td>
                            <td><%= r.getGender() != null ? r.getGender() : "—" %></td>
                            <td><%= r.getIdCard() != null ? r.getIdCard() : "—" %></td>
                            <td><%= r.getRelationship() != null ? r.getRelationship() : "—" %></td>
                            <td>
                                <% if (r.getAccountId() != null) { %>
                                <span class="badge badge-done"><%= r.getAccountUsername() %></span>
                                <% } else { %>
                                <span class="badge badge-empty">Chưa có</span>
                                <% } %>
                            </td>
                            <td class="action-cell">
                                <button class="btn-edit" onclick="fillForm('<%= r.getResidentId() %>', '<%= r.getApartmentId() %>', '<%= r.getFullName() %>', '<%= r.getBirthDate() != null ? r.getBirthDate() : "" %>', '<%= r.getGender() != null ? r.getGender() : "" %>', '<%= r.getIdCard() != null ? r.getIdCard() : "" %>', '<%= r.getRelationship() != null ? r.getRelationship() : "" %>')" title="Sửa">
                                    <i class="ti ti-edit"></i>
                                </button>
                                <form action="ManageResidentServlet" method="POST" style="display:inline" onsubmit="return confirm('Xóa hồ sơ cư dân này?');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="residentId" value="<%= r.getResidentId() %>">
                                    <button type="submit" class="btn-del" title="Xóa"><i class="ti ti-trash"></i></button>
                                </form>
                            </td>
                        </tr>
                        <% } } else { %>
                        <tr><td colspan="8"><div class="empty-state"><i class="ti ti-users"></i><p>Chưa có cư dân nào.</p></div></td></tr>
                        <% } %>
                    </tbody>
                </table></div>
            </div>

            <div class="form-card">
                <h3><i class="ti ti-user-plus" style="color:#2563eb"></i> Thêm / Sửa cư dân</h3>
                <form action="ManageResidentServlet" method="POST" id="resident-form">
                    <input type="hidden" name="action" id="f-action" value="add">
                    <input type="hidden" name="residentId" id="f-id" value="">

                    <div class="form-group">
                        <label>Căn hộ</label>
                        <select id="f-apartment" name="apartmentId" required>
                            <% if (apartmentList != null) for (Apartment a : apartmentList) { %>
                            <option value="<%= a.getId() %>"><%= a.getRoomNumber() %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Họ tên</label>
                        <input type="text" id="f-fullname" name="fullName" required>
                    </div>
                    <div class="form-group">
                        <label>Ngày sinh</label>
                        <input type="date" id="f-birthdate" name="birthDate">
                    </div>
                    <div class="form-group">
                        <label>Giới tính</label>
                        <select id="f-gender" name="gender">
                            <option value="">-- Chọn --</option>
                            <option value="Nam">Nam</option>
                            <option value="Nữ">Nữ</option>
                            <option value="Khác">Khác</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Số CCCD</label>
                        <input type="text" id="f-idcard" name="idCard">
                    </div>
                    <div class="form-group" style="margin-bottom:16px">
                        <label>Quan hệ với căn hộ</label>
                        <select id="f-relationship" name="relationship">
                            <option value="Chủ hộ">Chủ hộ</option>
                            <option value="Người thuê">Người thuê</option>
                            <option value="Vợ/Chồng">Vợ/Chồng</option>
                            <option value="Con">Con</option>
                            <option value="Khác">Khác</option>
                        </select>
                    </div>
                    <button type="submit" class="btn-submit"><i class="ti ti-device-floppy"></i> Lưu hồ sơ</button>
                </form>
                <p style="font-size:11px;color:#94a3b8;margin-top:12px">
                    Sau khi có hồ sơ ở đây, sang <strong>Quản trị tài khoản</strong> để cấp tài khoản
                    đăng nhập cho người đại diện (chủ hộ/người thuê) — hệ thống sẽ tự gán đúng căn hộ.
                </p>
            </div>
        </div>
    </div>

    <div class="footer">PRJ301 --- Nhóm: Thịnh | Cường | Việt | Bách</div>
</div>

<script>
    function fillForm(id, apartmentId, fullName, birthDate, gender, idCard, relationship) {
        document.getElementById('f-action').value = 'edit';
        document.getElementById('f-id').value = id;
        document.getElementById('f-apartment').value = apartmentId;
        document.getElementById('f-fullname').value = fullName;
        document.getElementById('f-birthdate').value = birthDate;
        document.getElementById('f-gender').value = gender;
        document.getElementById('f-idcard').value = idCard;
        document.getElementById('f-relationship').value = relationship;
        document.getElementById('resident-form').scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
</script>
</body>
</html>

