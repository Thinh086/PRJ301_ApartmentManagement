<%-- 
    Document   : manage-apartments
    Created on : Jun 24, 2026, 3:17:08 AM
    Author     : Admin
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="model.Apartment"%>
<%@page import="model.User"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Quản Lý Căn Hộ</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@tabler/icons-webfont@2.44.0/tabler-icons.min.css">
        <link rel="stylesheet" href="shared.css">
        <style>
            .form-row {
                display: grid;
                grid-template-columns: 1fr 1fr;
                gap: 20px;
                align-items: start;
                margin-bottom: 20px;
            }
            @media (max-width: 900px) {
                .form-row {
                    grid-template-columns: 1fr;
                }
            }
            .form-card {
                background: #fff;
                border-radius: 12px;
                border: 1px solid #e8ecf0;
                padding: 22px;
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
            .btn-submit {
                width: 100%;
                padding: 11px;
                background: #2563eb;
                color: white;
                border: none;
                border-radius: 8px;
                font-size: 14px;
                font-weight: 600;
                cursor: pointer;
                transition: background 0.15s;
                display: flex;
                align-items: center;
                justify-content: center;
                gap: 8px;
            }
            .btn-submit:hover {
                background: #1d4ed8;
            }
            .member-text {
                display: inline-block;
                vertical-align: middle;
                font-size: 12px;
                color: #64748b;
                max-width: 200px;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
            }
            /* Cột Thành viên co giãn nhưng không được phép đẩy cột Thao tác ra ngoài */
            table {
                table-layout: fixed;
            }
            th:nth-child(6), td:nth-child(6) {
                max-width: 220px;
                overflow: hidden;
            }
            th:last-child, td:last-child {
                width: 90px;
                white-space: nowrap;
            }
        </style>
    </head>
    <body>
        <div class="sidebar">
            <div class="sb-logo">
                <div class="sb-logo-icon"><i class="ti ti-building"></i></div>
                <div class="sb-logo-title">Quản Lý Chung Cư</div>
                <div class="sb-logo-sub">PRJ301 — FPT University</div>
            </div>
            <div class="sb-section">Điều hướng</div>
            <a href="index.html" class="sb-item"><i class="ti ti-layout-dashboard"></i> Tổng quan</a>
            <a href="AdminServlet" class="sb-item"><i class="ti ti-shield-lock"></i> Quản trị tài khoản</a>
            <a href="ManageApartmentServlet" class="sb-item active"><i class="ti ti-home"></i> Quản lý căn hộ</a>
            <a href="ManageResidentServlet" class="sb-item"><i class="ti ti-users-group"></i> Quản lý cư dân</a>
            <a href="ManageInvoiceServlet" class="sb-item"><i class="ti ti-receipt-2"></i> Quản lý hóa đơn</a>
            <a href="ManageRequestServlet" class="sb-item"><i class="ti ti-clipboard-list"></i> Điều phối yêu cầu</a>
            <a href="ManageRegistrationServlet" class="sb-item"><i class="ti ti-car"></i> Đăng ký xe &amp; chuyển đồ</a>
            <a href="TrackProgressServlet" class="sb-item"><i class="ti ti-chart-line"></i> Theo dõi tiến độ</a>
            <a href="EmployeeTaskServlet" class="sb-item"><i class="ti ti-users"></i> Nhân viên</a>
            <a href="ResidentServlet" class="sb-item"><i class="ti ti-user"></i> Dashboard Cư Dân</a>
            <%
    model.User navUserBottom = (model.User) session.getAttribute("user");
    String sbName = navUserBottom != null ? navUserBottom.getFullName() : "Ban Quản Lý";
    String sbInitials = sbName.length() >= 2 ? sbName.substring(0, 2).toUpperCase() : "BQ";
            %>
            <div class="sb-bottom">
                <div class="sb-user">
                    <div class="sb-avatar"><%= sbInitials %></div>
                    <div>
                        <div class="sb-uname"><%= sbName %></div>
                        <div class="sb-urole">PRJ301 --- Nhóm 1</div>
                    </div>
                </div>
                <a href="LogoutServlet" class="sb-item" style="margin-top:8px"><i class="ti ti-logout"></i> Đăng xuất</a>
            </div>
        </div>

        <div class="main">
            <div class="topbar">
                <div class="topbar-title"><i class="ti ti-home"></i> Quản lý căn hộ</div>
                <div class="topbar-right">
                    <a href="index.html" class="btn-topbar"><i class="ti ti-layout-dashboard"></i> Tổng quan</a>
                </div>
            </div>

            <div class="content">
                <%
                    Object flashMsg = session.getAttribute("flashMessage");
                    Object flashErr = session.getAttribute("flashError");
                    if (flashMsg != null) session.removeAttribute("flashMessage");
                    if (flashErr != null) session.removeAttribute("flashError");
                %>
                <% if (flashMsg != null) { %>
                <div class="alert alert-success"><i class="ti ti-circle-check"></i> <%= flashMsg %></div>
                <% } %>
                <% if (flashErr != null) { %>
                <div class="alert alert-error"><i class="ti ti-alert-circle"></i> <%= flashErr %></div>
                <% } %>
                <% if(request.getAttribute("message") != null) { %>
                <div class="alert alert-success"><i class="ti ti-circle-check"></i> <%= request.getAttribute("message") %></div>
                <% } %>
                <% if(request.getAttribute("error") != null) { %>
                <div class="alert alert-error"><i class="ti ti-alert-circle"></i> <%= request.getAttribute("error") %></div>
                <% } %>

                <div class="stats">
                    <%
                        List<Apartment> listStat = (List<Apartment>) request.getAttribute("apartments");
                        int total = listStat != null ? listStat.size() : 0;
                        int occupied = 0; int tenanted = 0; int empty = 0;
                        if (listStat != null) for (Apartment a : listStat) {
                            if (!"Trống".equals(a.getTenantName()) && !"null".equals(a.getTenantName())) tenanted++;
                            if (!"Chưa có".equals(a.getOwnerName())) occupied++;
                            else empty++;
                        }
                    %>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Tổng căn hộ</span><div class="stat-icon icon-navy"><i class="ti ti-building"></i></div></div>
                        <div class="stat-num"><%= total %></div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Có chủ hộ</span><div class="stat-icon icon-green"><i class="ti ti-home-check"></i></div></div>
                        <div class="stat-num"><%= occupied %></div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Đang cho thuê</span><div class="stat-icon icon-blue"><i class="ti ti-key"></i></div></div>
                        <div class="stat-num"><%= tenanted %></div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Căn hộ trống</span><div class="stat-icon icon-amber"><i class="ti ti-home-off"></i></div></div>
                        <div class="stat-num"><%= empty %></div>
                    </div>
                </div>

                <div class="form-row">
                    <div class="form-card">
                        <h3><i class="ti ti-square-rounded-plus" style="color:#16a34a"></i> Thêm căn hộ trống mới</h3>
                        <form action="ManageApartmentServlet" method="POST">
                            <input type="hidden" name="action" value="addApartment">
                            <div class="form-group" style="margin-bottom:12px">
                                <label>Mã căn hộ</label>
                                <input type="text" name="newApartmentCode" placeholder="VD: A101" pattern="[A-Za-z][0-9]{3}" maxlength="4" style="text-transform:uppercase" required>
                                <small style="color:#94a3b8;font-size:11px">Đúng 1 chữ cái + 3 chữ số (chữ cái = dãy nhà, 3 số = tầng + số phòng).</small>
                            </div>
                            <div class="form-group" style="margin-bottom:12px">
                                <label>Tầng <span style="font-weight:400;color:#94a3b8">(không bắt buộc)</span></label>
                                <input type="number" name="newFloor" placeholder="VD: 1">
                            </div>
                            <div class="form-group" style="margin-bottom:16px">
                                <label>Diện tích m² <span style="font-weight:400;color:#94a3b8">(không bắt buộc)</span></label>
                                <input type="number" step="0.1" name="newArea" placeholder="VD: 65.0">
                            </div>
                            <button type="submit" class="btn-submit" style="background:#16a34a"><i class="ti ti-plus"></i> Thêm căn hộ</button>
                        </form>
                        <p style="font-size:11px;color:#94a3b8;margin-top:12px">
                            Căn hộ mới sẽ ở trạng thái <strong>Trống</strong>, chưa có chủ hộ/người thuê —
                            gán ở khung "Cập nhật thông tin" bên cạnh sau khi đã có tài khoản chủ hộ.
                        </p>
                    </div>

                    <div class="form-card">
                        <h3><i class="ti ti-edit" style="color:#2563eb"></i> Cập nhật thông tin</h3>
                        <form action="ManageApartmentServlet" method="POST">
                            <input type="hidden" name="action" value="update">
                            <div class="form-group" style="margin-bottom:12px">
                                <label>ID căn hộ cần sửa</label>
                                <input type="number" id="f-id" name="apartmentId" placeholder="Bấm nút Sửa ở danh sách bên dưới" readonly>
                            </div>
                            <div class="form-group" style="margin-bottom:12px">
                                <label>Mã căn hộ</label>
                                <input type="text" id="f-room" name="roomNumber" placeholder="VD: A101" required>
                            </div>
                            <div class="form-group" style="margin-bottom:12px">
                                <label>Tầng <span style="font-weight:400;color:#94a3b8">(không bắt buộc)</span></label>
                                <input type="number" id="f-floor" name="floor" placeholder="VD: 1">
                            </div>
                            <div class="form-group" style="margin-bottom:12px">
                                <label>Diện tích m² <span style="font-weight:400;color:#94a3b8">(không bắt buộc)</span></label>
                                <input type="number" step="0.1" id="f-area" name="area" placeholder="VD: 65.0">
                            </div>
                            <div class="form-group" style="margin-bottom:12px">
                                <label>Chủ hộ</label>
                                <select id="f-owner" name="ownerAccountId">
                                    <option value="">-- Chưa gán chủ hộ --</option>
                                    <%
                                        List<User> ownerAccounts = (List<User>) request.getAttribute("ownerAccounts");
                                        if (ownerAccounts != null) for (User u : ownerAccounts) {
                                    %>
                                    <option value="<%= u.getAccountId() %>"><%= u.getFullName() %> (<%= u.getUsername() %>)</option>
                                    <% } %>
                                </select>
                                <small style="color:#94a3b8;font-size:11px">Không thấy tên? Tạo tài khoản ở <a href="AdminServlet" target="_blank">Quản trị tài khoản</a> (vai trò "Chủ căn hộ") trước.</small>
                            </div>
                            <div class="form-group" style="margin-bottom:12px">
                                <label>Thành viên sinh sống</label>
                                <div style="font-size:12px;color:#64748b;background:#f8fafc;border:1px solid #e2e8f0;border-radius:7px;padding:9px 12px;">
                                    Quản lý đầy đủ hồ sơ (ngày sinh, CCCD, quan hệ...) ở trang
                                    <a href="ManageResidentServlet" target="_blank"><strong>Quản lý cư dân</strong></a>.
                                </div>
                            </div>
                            <div class="form-group" style="margin-bottom:16px">
                                <label>Người thuê lại (nếu có)</label>
                                <select id="f-tenant" name="tenantAccountId">
                                    <option value="">-- Không có người thuê --</option>
                                    <%
                                        List<User> tenantAccounts = (List<User>) request.getAttribute("tenantAccounts");
                                        if (tenantAccounts != null) for (User u : tenantAccounts) {
                                    %>
                                    <option value="<%= u.getAccountId() %>"><%= u.getFullName() %> (<%= u.getUsername() %>)</option>
                                    <% } %>
                                </select>
                                <small style="color:#94a3b8;font-size:11px">Không thấy tên? Tạo tài khoản ở <a href="AdminServlet" target="_blank">Quản trị tài khoản</a> (vai trò "Người thuê") trước.</small>
                            </div>
                            <button type="submit" class="btn-submit"><i class="ti ti-device-floppy"></i> Lưu thay đổi</button>
                        </form>
                    </div>
                </div>

                <div class="card">
                    <div class="card-header">
                        <div class="card-header-title"><i class="ti ti-list"></i> Danh sách căn hộ</div>
                    </div>
                    <div class="table-wrap"><table>
                        <thead>
                            <tr>
                                <th>ID</th><th>Mã phòng</th><th>Tầng</th><th>Diện tích</th><th>Chủ hộ</th><th>Thành viên</th><th>Người thuê</th><th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <%
                                List<Apartment> list = (List<Apartment>) request.getAttribute("apartments");
                                if (list != null && !list.isEmpty()) {
                                    for (Apartment a : list) {
                                        boolean hasTenant = a.getTenantName() != null && !"Trống".equals(a.getTenantName()) && !"null".equals(a.getTenantName());
                                        String members = a.getMembersList() != null && !"null".equals(a.getMembersList()) && !"Không có".equals(a.getMembersList()) ? a.getMembersList() : "—";
                            %>
                            <tr>
                                <td class="td-id"><%= a.getId() %></td>
                                <td><span class="apt-code"><%= a.getRoomNumber() %></span></td>
                                <td><%= a.getFloor() != null ? a.getFloor() : "—" %></td>
                                <td><%= a.getArea() != null ? a.getArea() + " m²" : "—" %></td>
                                <td class="td-bold"><%= a.getOwnerName() %></td>
                                <td><span class="member-text" title="<%= members %>"><%= members %></span></td>
                                <td>
                                    <% if (hasTenant) { %>
                                    <span class="badge badge-processing"><%= a.getTenantName() %></span>
                                    <% } else { %>
                                    <span class="badge badge-empty">Trống</span>
                                    <% } %>
                                </td>
                                <td>
                                    <button class="btn-icon" onclick="fillForm('<%= a.getId() %>', '<%= a.getRoomNumber() %>', '<%= a.getOwnerAccountId() != null ? a.getOwnerAccountId() : "" %>', '<%= a.getTenantAccountId() != null ? a.getTenantAccountId() : "" %>', '<%= a.getFloor() != null ? a.getFloor() : "" %>', '<%= a.getArea() != null ? a.getArea() : "" %>')" title="Chỉnh sửa">
                                        <i class="ti ti-edit"></i>
                                    </button>
                                </td>
                            </tr>
                            <% } } else { %>
                            <tr><td colspan="8"><div class="empty-state"><i class="ti ti-home-off"></i><p>Không có dữ liệu căn hộ.</p></div></td></tr>
                                            <% } %>
                        </tbody>
                    </table></div>
                </div>
            </div>
            <div class="footer">PRJ301 — Nhóm: Thịnh | Cường | Việt | Bách</div>
        </div>

        <script>
            function fillForm(id, room, ownerAccountId, tenantAccountId, floor, area) {
                document.getElementById('f-id').value = id;
                document.getElementById('f-room').value = room;
                document.getElementById('f-owner').value = ownerAccountId;
                document.getElementById('f-tenant').value = tenantAccountId;
                document.getElementById('f-floor').value = floor;
                document.getElementById('f-area').value = area;
                document.getElementById('f-id').scrollIntoView({behavior: 'smooth', block: 'center'});
            }
        </script>
    </body>
</html>