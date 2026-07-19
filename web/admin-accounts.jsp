<%-- 
    Document   : admin-account
    Created on : Jul 2, 2026, 9:57:48 PM
    Author     : Admin
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="model.User"%>
<%@page import="model.Resident"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Quản Trị Tài Khoản</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@tabler/icons-webfont@2.44.0/tabler-icons.min.css">
        <link rel="stylesheet" href="shared.css">
        <style>
            .layout {
                display: grid;
                grid-template-columns: 1fr 340px;
                gap: 20px;
                align-items: start;
            }
            .form-card {
                background: #fff;
                border-radius: 12px;
                border: 1px solid #e8ecf0;
                padding: 22px;
                position: sticky;
                top: 90px;
            }
            .form-card h3 {
                font-size: 14px;
                font-weight: 600;
                color: #1e3a5f;
                margin-bottom: 18px;
                padding-bottom: 12px;
                border-bottom: 1px solid #f1f5f9;
                display: flex;
                align-items: center;
                gap: 8px;
            }
            .form-group {
                margin-bottom: 13px;
            }
            .form-group label {
                font-size: 12px;
                font-weight: 600;
                color: #475569;
                display: block;
                margin-bottom: 5px;
            }
            .form-group input, .form-group select {
                width: 100%;
                padding: 9px 12px;
                border: 1px solid #e2e8f0;
                border-radius: 7px;
                font-size: 13px;
                font-family: inherit;
                color: #1e293b;
                box-sizing: border-box;
            }
            .form-group input:focus, .form-group select:focus {
                border-color: #2563eb;
                outline: none;
                box-shadow: 0 0 0 3px rgba(37,99,235,0.08);
            }
            .btn-submit {
                width: 100%;
                padding: 11px;
                background: #2563eb;
                color: #fff;
                border: none;
                border-radius: 8px;
                font-size: 14px;
                font-weight: 600;
                cursor: pointer;
                display: flex;
                align-items: center;
                justify-content: center;
                gap: 8px;
            }
            .btn-submit:hover {
                background: #1d4ed8;
            }
            .role-badge {
                padding: 3px 10px;
                border-radius: 20px;
                font-size: 11px;
                font-weight: 600;
            }
            .role-1 {
                background: #ede9fe;
                color: #6d28d9;
            }
            .role-2 {
                background: #dbeafe;
                color: #1d4ed8;
            }
            .role-3 {
                background: #d1fae5;
                color: #047857;
            }
            .role-4 {
                background: #fef3c7;
                color: #b45309;
            }
            .role-5 {
                background: #ffe4e6;
                color: #be123c;
            }
            .action-cell {
                display: flex;
                gap: 6px;
            }
            .action-cell button, .action-cell a {
                border: none;
                border-radius: 6px;
                padding: 5px 8px;
                font-size: 12px;
                cursor: pointer;
            }
            .btn-edit {
                background: #eff6ff;
                color: #2563eb;
            }
            .btn-lock {
                background: #fef3c7;
                color: #b45309;
            }
            .btn-unlock {
                background: #d1fae5;
                color: #047857;
            }
            .btn-del {
                background: #fee2e2;
                color: #dc2626;
            }
            .inactive-row {
                opacity: 0.5;
            }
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
            <a href="AdminServlet" class="sb-item active"><i class="ti ti-shield-lock"></i> Quản trị tài khoản</a>
            <a href="ManageApartmentServlet" class="sb-item"><i class="ti ti-home"></i> Quản lý căn hộ</a>
            <a href="ManageResidentServlet" class="sb-item"><i class="ti ti-users-group"></i> Quản lý cư dân</a>
            <a href="ManageInvoiceServlet" class="sb-item"><i class="ti ti-receipt-2"></i> Quản lý hóa đơn</a>
            <a href="ManageRequestServlet" class="sb-item"><i class="ti ti-clipboard-list"></i> Điều phối yêu cầu</a>
            <a href="ManageRegistrationServlet" class="sb-item"><i class="ti ti-car"></i> Đăng ký xe &amp; chuyển đồ</a>
            <a href="TrackProgressServlet" class="sb-item"><i class="ti ti-chart-line"></i> Theo dõi tiến độ</a>
            <a href="EmployeeTaskServlet" class="sb-item"><i class="ti ti-users"></i> Nhân viên</a>
            <a href="ResidentServlet" class="sb-item"><i class="ti ti-user"></i> Dashboard Cư Dân</a>

            <div class="sb-bottom">
                <div class="sb-user">
                    <div class="sb-avatar">AD</div>
                    <div>
                        <div class="sb-uname"><%= ((model.User) session.getAttribute("user")) != null ? ((model.User) session.getAttribute("user")).getFullName() : "Admin" %></div>
                        <div class="sb-urole">Quản trị viên</div>
                    </div>
                </div>
                <a href="LogoutServlet" class="sb-item" style="margin-top:8px"><i class="ti ti-logout"></i> Đăng xuất</a>
            </div>
        </div>

        <div class="main">
            <div class="topbar">
                <div class="topbar-title"><i class="ti ti-shield-lock"></i> Quản trị tài khoản</div>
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
                    List<User> accountList = (List<User>) request.getAttribute("accountList");
                    int total = accountList != null ? accountList.size() : 0;
                %>

                <div class="stats">
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Tổng tài khoản</span><div class="stat-icon icon-navy"><i class="ti ti-users"></i></div></div>
                        <div class="stat-num"><%= total %></div>
                    </div>
                </div>

                <div class="layout">
                    <div class="card">
                        <div class="card-header">
                            <div class="card-header-title"><i class="ti ti-list"></i> Danh sách tài khoản</div>
                        </div>
                        <div class="table-wrap"><table>
                            <thead>
                                <tr>
                                    <th>ID</th><th>Username</th><th>Họ tên</th><th>Email</th><th>SĐT</th>
                                    <th>Vai trò</th><th>Trạng thái</th><th>Ngày tạo</th><th style="width:170px">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                    if (accountList != null && !accountList.isEmpty()) {
                                        for (User a : accountList) {
                                %>
                                <tr class="<%= a.isActive() ? "" : "inactive-row" %>">
                                    <td class="td-id"><%= a.getAccountId() %></td>
                                    <td class="td-bold"><%= a.getUsername() %></td>
                                    <td><%= a.getFullName() %></td>
                                    <td><%= a.getEmail() != null ? a.getEmail() : "---" %></td>
                                    <td><%= a.getPhone() != null ? a.getPhone() : "---" %></td>
                                    <td><span class="role-badge role-<%= a.getRoleId() %>"><%= a.getRoleName() %></span></td>
                                    <td><%= a.isActive() ? "<span class=\"badge badge-done\">Hoạt động</span>" : "<span class=\"badge badge-reject\">Đã khóa</span>" %></td>
                                    <td><%= a.getCreatedAt() != null ? a.getCreatedAt() : "---" %></td>
                                    <td class="action-cell">
                                        <button class="btn-edit" onclick="fillEdit(<%= a.getAccountId() %>, '<%= a.getUsername() %>', '<%= a.getFullName() %>', '<%= a.getEmail()!=null?a.getEmail():"" %>', '<%= a.getPhone()!=null?a.getPhone():"" %>',<%= a.getRoleId() %>)" title="Sửa"><i class="ti ti-edit"></i></button>
                                        <form action="AdminServlet" method="POST" style="display:inline">
                                            <input type="hidden" name="action" value="toggle">
                                            <input type="hidden" name="accountId" value="<%= a.getAccountId() %>">
                                            <input type="hidden" name="active" value="<%= a.isActive() ? "0" : "1" %>">
                                            <button type="submit" class="<%= a.isActive() ? "btn-lock" : "btn-unlock" %>" title="<%= a.isActive() ? "Khóa" : "Mở khóa" %>">
                                                <i class="ti <%= a.isActive() ? "ti-lock" : "ti-lock-open" %>"></i>
                                            </button>
                                        </form>
                                        <form action="AdminServlet" method="POST" style="display:inline" onsubmit="return confirm('Xóa vĩnh viễn tài khoản này?');">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="accountId" value="<%= a.getAccountId() %>">
                                            <button type="submit" class="btn-del" title="Xóa"><i class="ti ti-trash"></i></button>
                                        </form>
                                    </td>
                                </tr>
                                <% } } else { %>
                                <tr><td colspan="9"><div class="empty-state"><i class="ti ti-users"></i><p>Chưa có tài khoản nào.</p></div></td></tr>
                                                <% } %>
                            </tbody>
                        </table></div>
                    </div>

                    <div class="form-card">
                        <h3><i class="ti ti-user-plus" style="color:#2563eb"></i> Thêm / Sửa tài khoản</h3>
                        <form action="AdminServlet" method="POST" id="account-form">
                            <input type="hidden" name="action" id="f-action" value="add">
                            <input type="hidden" name="accountId" id="f-id" value="">

                            <div class="form-group">
                                <label>Username</label>
                                <input type="text" id="f-username" name="username" pattern="[A-Za-z0-9_]{4,50}"
                                       title="4-50 ký tự, chỉ gồm chữ, số, dấu gạch dưới, không dấu cách" required>
                            </div>
                            <div class="form-group">
                                <label>Mật khẩu <span style="font-weight:400;color:#94a3b8">(bỏ trống nếu không đổi khi sửa)</span></label>
                                <input type="password" id="f-password" name="password" minlength="6" maxlength="255" placeholder="Tối thiểu 6 ký tự">
                            </div>
                            <div class="form-group" id="fullname-group">
                                <label>Họ tên</label>
                                <input type="text" id="f-fullname" name="fullName" maxlength="100">
                            </div>
                            <div class="form-group" id="resident-group" style="display:none">
                                <label>Chọn cư dân (chưa có tài khoản)</label>
                                <select id="f-resident" name="residentId">
                                    <option value="">-- Chọn cư dân --</option>
                                    <%
                                        List<Resident> residentsWithoutAccount = (List<Resident>) request.getAttribute("residentsWithoutAccount");
                                        if (residentsWithoutAccount != null) for (Resident r : residentsWithoutAccount) {
                                    %>
                                    <option value="<%= r.getResidentId() %>"><%= r.getFullName() %> — Căn hộ <%= r.getApartmentCode() %> (<%= r.getRelationship() %>)</option>
                                    <% } %>
                                </select>
                                <small style="color:#94a3b8;font-size:11px">Không thấy tên? Thêm hồ sơ ở <a href="ManageResidentServlet" target="_blank">Quản lý cư dân</a> trước. Họ tên tài khoản sẽ tự lấy theo hồ sơ đã chọn.</small>
                            </div>
                            <div class="form-group">
                                <label>Email</label>
                                <input type="email" id="f-email" name="email" maxlength="100" placeholder="ten@vidu.com">
                            </div>
                            <div class="form-group">
                                <label>Số điện thoại</label>
                                <input type="tel" id="f-phone" name="phone" pattern="0\d{9}" maxlength="10"
                                       title="Đúng 10 chữ số, bắt đầu bằng 0" placeholder="0912345678">
                            </div>
                            <div class="form-group">
                                <label>Vai trò</label>
                                <select id="f-role" name="roleId" required onchange="updateFormMode()">
                                    <option value="1">Admin</option>
                                    <option value="2">Ban quản lý</option>
                                    <option value="3">Nhân viên</option>
                                    <option value="4" selected>Chủ căn hộ</option>
                                    <option value="5">Đại diện thuê</option>
                                </select>
                            </div>

                            <button type="submit" class="btn-submit"><i class="ti ti-device-floppy"></i> Lưu tài khoản</button>
                        </form>
                    </div>
                </div>
            </div>

            <div class="footer">PRJ301 --- Nhóm: Thịnh | Cường | Việt | Bách</div>
        </div>

        <script>
            function updateFormMode() {
                var role = document.getElementById('f-role').value;
                var isEdit = document.getElementById('f-action').value === 'edit';
                // Chỉ dùng chế độ "chọn cư dân" khi THÊM MỚI (add) và vai trò là Chủ căn hộ/Người thuê.
                // Khi SỬA tài khoản đã tồn tại, vẫn dùng ô Họ tên như trước (không đổi liên kết cư dân/căn hộ ở đây).
                var isResidentMode = (role === '4' || role === '5') && !isEdit;
                document.getElementById('fullname-group').style.display = isResidentMode ? 'none' : 'block';
                document.getElementById('resident-group').style.display = isResidentMode ? 'block' : 'none';
                document.getElementById('f-fullname').required = !isResidentMode;
                document.getElementById('f-resident').required = isResidentMode;
            }

            function fillEdit(id, username, fullName, email, phone, roleId) {
                document.getElementById('f-action').value = 'edit';
                document.getElementById('f-id').value = id;
                document.getElementById('f-username').value = username;
                document.getElementById('f-username').readOnly = true; // không cho đổi username khi sửa
                document.getElementById('f-password').value = '';
                document.getElementById('f-fullname').value = fullName;
                document.getElementById('f-email').value = email;
                document.getElementById('f-phone').value = phone;
                document.getElementById('f-role').value = roleId;
                updateFormMode();
                document.getElementById('account-form').scrollIntoView({behavior: 'smooth', block: 'center'});
            }

            updateFormMode();
        </script>
    </body>
</html>
