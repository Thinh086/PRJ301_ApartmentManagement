<%-- 
    Document   : manage-registrations
    Author     : Thịnh
    Trang duyệt đăng ký trông xe (VehicleRegistration) và đăng ký chuyển đồ
    vào/ra (MoveRegistration) do cư dân gửi từ Dashboard Cư Dân.
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="model.VehicleRegistration"%>
<%@page import="model.MoveRegistration"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Đăng Ký Xe & Chuyển Đồ</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@tabler/icons-webfont@2.44.0/tabler-icons.min.css">
        <link rel="stylesheet" href="shared.css">
        <style>
            .btn-approve, .btn-reject {
                border: none; border-radius: 6px; padding: 6px 10px; font-size: 12px;
                cursor: pointer; color: #fff; margin-right: 4px;
            }
            .btn-approve { background: #16a34a; }
            .btn-reject { background: #dc2626; }
            .section-title {
                font-size: 14px; font-weight: 600; color: #1e3a5f; margin: 24px 0 10px;
                display: flex; align-items: center; gap: 8px;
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
            <a href="ManageApartmentServlet" class="sb-item"><i class="ti ti-home"></i> Quản lý căn hộ</a>
            <a href="ManageResidentServlet" class="sb-item"><i class="ti ti-users-group"></i> Quản lý cư dân</a>
            <a href="ManageInvoiceServlet" class="sb-item"><i class="ti ti-receipt-2"></i> Quản lý hóa đơn</a>
            <a href="ManageRequestServlet" class="sb-item"><i class="ti ti-clipboard-list"></i> Điều phối yêu cầu</a>
            <a href="ManageRegistrationServlet" class="sb-item active"><i class="ti ti-car"></i> Đăng ký xe &amp; chuyển đồ</a>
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
                <div class="topbar-title"><i class="ti ti-car"></i> Đăng ký xe &amp; chuyển đồ</div>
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

                <div class="section-title"><i class="ti ti-car" style="color:#2563eb"></i> Đăng ký trông xe</div>
                <div class="card">
                    <div class="table-wrap"><table>
                        <thead>
                            <tr><th>Căn hộ</th><th>Người đăng ký</th><th>Loại xe</th><th>Biển số</th><th>Ngày đăng ký</th><th>Ngày kết thúc</th><th>Trạng thái</th><th>Thao tác</th></tr>
                        </thead>
                        <tbody>
                            <%
                                List<VehicleRegistration> vehicleList = (List<VehicleRegistration>) request.getAttribute("vehicleList");
                                if (vehicleList != null && !vehicleList.isEmpty()) {
                                    for (VehicleRegistration v : vehicleList) {
                                        String badgeClass = "Đã duyệt".equals(v.getStatus()) ? "badge-approved"
                                                : "Từ chối".equals(v.getStatus()) ? "badge-reject"
                                                : "Đã hủy".equals(v.getStatus()) ? "badge-empty" : "badge-pending";
                            %>
                            <tr>
                                <td class="td-bold"><%= v.getApartmentCode() %></td>
                                <td><%= v.getRegistrantName() %></td>
                                <td><%= v.getVehicleType() %></td>
                                <td><%= v.getLicensePlate() != null ? v.getLicensePlate() : "—" %></td>
                                <td><%= v.getStartDate() %></td>
                                <td><%= v.getEndDate() != null ? v.getEndDate() : "—" %></td>
                                <td><span class="badge <%= badgeClass %>"><%= v.getStatus() %></span></td>
                                <td>
                                    <% if ("Chờ duyệt".equals(v.getStatus())) { %>
                                    <form action="ManageRegistrationServlet" method="POST" style="display:inline">
                                        <input type="hidden" name="type" value="vehicle">
                                        <input type="hidden" name="id" value="<%= v.getRegId() %>">
                                        <input type="hidden" name="status" value="Đã duyệt">
                                        <button type="submit" class="btn-approve"><i class="ti ti-check"></i> Duyệt</button>
                                    </form>
                                    <form action="ManageRegistrationServlet" method="POST" style="display:inline">
                                        <input type="hidden" name="type" value="vehicle">
                                        <input type="hidden" name="id" value="<%= v.getRegId() %>">
                                        <input type="hidden" name="status" value="Từ chối">
                                        <button type="submit" class="btn-reject"><i class="ti ti-x"></i> Từ chối</button>
                                    </form>
                                    <% } else { %>—<% } %>
                                </td>
                            </tr>
                            <% } } else { %>
                            <tr><td colspan="8"><div class="empty-state"><i class="ti ti-car"></i><p>Chưa có đăng ký trông xe nào.</p></div></td></tr>
                            <% } %>
                        </tbody>
                    </table></div>
                </div>

                <div class="section-title"><i class="ti ti-truck" style="color:#f59e0b"></i> Đăng ký chuyển đồ vào/ra</div>
                <div class="card">
                    <div class="table-wrap"><table>
                        <thead>
                            <tr><th>Căn hộ</th><th>Người đăng ký</th><th>Hình thức</th><th>Ngày</th><th>Khung giờ</th><th>Ghi chú</th><th>Trạng thái</th><th>Thao tác</th></tr>
                        </thead>
                        <tbody>
                            <%
                                List<MoveRegistration> moveList = (List<MoveRegistration>) request.getAttribute("moveList");
                                if (moveList != null && !moveList.isEmpty()) {
                                    for (MoveRegistration m : moveList) {
                                        String badgeClass = "Đã duyệt".equals(m.getStatus()) ? "badge-approved"
                                                : "Từ chối".equals(m.getStatus()) ? "badge-reject" : "badge-pending";
                            %>
                            <tr>
                                <td class="td-bold"><%= m.getApartmentCode() %></td>
                                <td><%= m.getRegistrantName() %></td>
                                <td><%= m.getMoveType() %></td>
                                <td><%= m.getMoveDate() %></td>
                                <td><%= m.getTimeSlot() != null ? m.getTimeSlot() : "—" %></td>
                                <td><%= m.getDescription() != null ? m.getDescription() : "—" %></td>
                                <td><span class="badge <%= badgeClass %>"><%= m.getStatus() %></span></td>
                                <td>
                                    <% if ("Chờ duyệt".equals(m.getStatus())) { %>
                                    <form action="ManageRegistrationServlet" method="POST" style="display:inline">
                                        <input type="hidden" name="type" value="move">
                                        <input type="hidden" name="id" value="<%= m.getMoveId() %>">
                                        <input type="hidden" name="status" value="Đã duyệt">
                                        <button type="submit" class="btn-approve"><i class="ti ti-check"></i> Duyệt</button>
                                    </form>
                                    <form action="ManageRegistrationServlet" method="POST" style="display:inline">
                                        <input type="hidden" name="type" value="move">
                                        <input type="hidden" name="id" value="<%= m.getMoveId() %>">
                                        <input type="hidden" name="status" value="Từ chối">
                                        <button type="submit" class="btn-reject"><i class="ti ti-x"></i> Từ chối</button>
                                    </form>
                                    <% } else { %>—<% } %>
                                </td>
                            </tr>
                            <% } } else { %>
                            <tr><td colspan="8"><div class="empty-state"><i class="ti ti-truck"></i><p>Chưa có đăng ký chuyển đồ nào.</p></div></td></tr>
                            <% } %>
                        </tbody>
                    </table></div>
                </div>
            </div>
            <div class="footer">PRJ301 — Nhóm: Thịnh | Cường | Việt | Bách</div>
        </div>
    </body>
</html>
