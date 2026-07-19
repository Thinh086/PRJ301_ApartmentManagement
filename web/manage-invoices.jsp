<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="model.Invoice"%>
<%@page import="model.BillDetailItem"%>
<%@page import="model.Apartment"%>
<%@page import="model.ServiceType"%>
<%@page import="model.User"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Quản Lý Hóa Đơn</title>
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
                transition: background 0.15s;
            }
            .btn-submit:hover {
                background: #1d4ed8;
            }
            .recipient-name {
                font-weight: 600;
                color: #1e293b;
            }
            .recipient-role {
                font-size: 11px;
                color: #94a3b8;
            }
            .btn-view {
                background: #f8fafc;
                border: 1px solid #e2e8f0;
                color: #64748b;
                padding: 6px 10px;
                border-radius: 7px;
                cursor: pointer;
                font-size: 12px;
                font-weight: 600;
                display: inline-flex;
                align-items: center;
                gap: 4px;
            }
            .btn-view:hover {
                background: #eff6ff;
                border-color: #2563eb;
                color: #2563eb;
            }
            .detail-inner {
                padding: 16px;
                background: #f8fafc;
                border-radius: 8px;
                margin: 6px 0;
            }
            .detail-row td {
                padding: 0 !important;
            }
            .add-line-form {
                display: grid;
                grid-template-columns: 1.4fr 0.7fr 0.9fr 1.2fr auto;
                gap: 8px;
                align-items: end;
                margin-top: 12px;
                padding-top: 12px;
                border-top: 1px dashed #e2e8f0;
            }
            .add-line-form .form-group {
                margin: 0;
            }
            .add-line-form label {
                font-size: 11px;
            }
            .add-line-form input, .add-line-form select {
                padding: 7px 8px;
                font-size: 12px;
            }
            .row-actions {
                display: flex;
                gap: 8px;
                margin-top: 12px;
                justify-content: flex-end;
            }
            .btn-danger {
                background: #fff1f2;
                color: #be123c;
                border: 1px solid #fecdd3;
            }
            .btn-danger:hover {
                background: #fecdd3;
            }
            .btn-tiny {
                padding: 4px 8px;
                font-size: 11px;
                border-radius: 5px;
            }
            table.detail-table th, table.detail-table td {
                font-size: 12px;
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
            <a href="AdminServlet" class="sb-item"><i class="ti ti-shield-lock"></i> Quản trị tài khoản</a>
            <a href="ManageApartmentServlet" class="sb-item"><i class="ti ti-home"></i> Quản lý căn hộ</a>
            <a href="ManageResidentServlet" class="sb-item"><i class="ti ti-users-group"></i> Quản lý cư dân</a>
            <a href="ManageInvoiceServlet" class="sb-item active"><i class="ti ti-receipt-2"></i> Quản lý hóa đơn</a>
            <a href="ManageRequestServlet" class="sb-item"><i class="ti ti-clipboard-list"></i> Điều phối yêu cầu</a>
            <a href="ManageRegistrationServlet" class="sb-item"><i class="ti ti-car"></i> Đăng ký xe &amp; chuyển đồ</a>
            <a href="TrackProgressServlet" class="sb-item"><i class="ti ti-chart-line"></i> Theo dõi tiến độ</a>
            <a href="EmployeeTaskServlet" class="sb-item"><i class="ti ti-users"></i> Nhân viên</a>
            <a href="ResidentServlet" class="sb-item"><i class="ti ti-user"></i> Dashboard Cư Dân</a>

            <%
                User navUser = (User) session.getAttribute("user");
                String sbName = navUser != null ? navUser.getFullName() : "Ban Quản Lý";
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
                <div class="topbar-title"><i class="ti ti-receipt-2"></i> Quản lý hóa đơn</div>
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
                    List<Invoice> invoiceList = (List<Invoice>) request.getAttribute("invoiceList");
                    List<Apartment> apartmentList = (List<Apartment>) request.getAttribute("apartmentList");
                    List<ServiceType> serviceTypeList = (List<ServiceType>) request.getAttribute("serviceTypeList");

                    int total = invoiceList != null ? invoiceList.size() : 0;
                    int unpaid = 0;
                    double totalRevenue = 0, totalDebt = 0;
                    if (invoiceList != null) {
                        for (Invoice iv : invoiceList) {
                            if (iv.isPaid()) totalRevenue += iv.getTotalAmount();
                            else { unpaid++; totalDebt += iv.getTotalAmount(); }
                        }
                    }

                    int currentRoleId = navUser != null ? navUser.getRoleId() : 0;
                    boolean canDeleteBill = currentRoleId == 1 || currentRoleId == 2;
                %>

                <div class="stats">
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Tổng hóa đơn</span><div class="stat-icon icon-navy"><i class="ti ti-receipt"></i></div></div>
                        <div class="stat-num"><%= total %></div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Chưa thanh toán</span><div class="stat-icon icon-amber"><i class="ti ti-alert-circle"></i></div></div>
                        <div class="stat-num"><%= unpaid %></div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Đã thu</span><div class="stat-icon icon-green"><i class="ti ti-circle-check"></i></div></div>
                        <div class="stat-num" style="font-size:18px"><%= String.format("%,.0f", totalRevenue) %>đ</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Còn phải thu</span><div class="stat-icon icon-red"><i class="ti ti-coin"></i></div></div>
                        <div class="stat-num" style="font-size:18px"><%= String.format("%,.0f", totalDebt) %>đ</div>
                    </div>
                </div>

                <div class="card" style="margin-bottom:20px;">
                    <div class="card-header">
                        <div class="card-header-title"><i class="ti ti-info-circle"></i> Cách hoạt động</div>
                    </div>
                    <div style="padding:16px 20px;display:grid;grid-template-columns:repeat(3,1fr);gap:16px;font-size:12px;color:#475569;">
                        <div><strong style="color:#2563eb">Bước 1 — Tạo hóa đơn</strong><br>Chọn căn hộ + tháng/năm ở khung bên phải rồi bấm "Tạo & gửi hóa đơn". Hóa đơn được tạo <em>trống</em> (chưa có tiền) và đã "gửi" tới đúng chủ hộ/người thuê của căn hộ đó.</div>
                        <div><strong style="color:#2563eb">Bước 2 — Thêm dịch vụ</strong><br>Hệ thống tự mở sẵn hóa đơn vừa tạo. Chọn từng dịch vụ (nước, điện, gửi xe...), nhập số lượng rồi bấm "Thêm". Tổng tiền cộng dồn tự động sau mỗi dòng.</div>
                        <div><strong style="color:#2563eb">Bước 3 — Thu tiền</strong><br>Khi cư dân đã nộp tiền, bấm icon <i class="ti ti-cash"></i> trên dòng hóa đơn để đánh dấu "Đã thanh toán".</div>
                    </div>
                </div>

                <div class="layout">
                    <!-- DANH SÁCH HÓA ĐƠN -->
                    <div class="card">
                        <div class="card-header">
                            <div class="card-header-title"><i class="ti ti-list"></i> Danh sách hóa đơn đã gửi</div>
                        </div>
                        <div class="table-wrap"><table>
                            <thead>
                                <tr>
                                    <th style="width:70px">Căn hộ</th>
                                    <th style="width:150px">Người nhận</th>
                                    <th style="width:90px">Tháng</th>
                                    <th>Tổng tiền</th>
                                    <th style="width:130px">Trạng thái</th>
                                    <th style="width:190px">Thao tác</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                    Integer newBillId = (Integer) request.getAttribute("newBillId");
                                    if (invoiceList != null && !invoiceList.isEmpty()) {
                                    for (Invoice inv : invoiceList) {
                                        String rowId = "inv-detail-" + inv.getBillId();
                                        String badgeClass = inv.isPaid() ? "badge-done" : "badge-pending";
                                %>
                                <tr>
                                    <td><span class="apt-code"><%= inv.getApartmentCode() %></span></td>
                                    <td class="wrap-text">
                                        <div class="recipient-name"><%= inv.getRecipientName() %></div>
                                        <div class="recipient-role"><%= inv.getRecipientRole() %></div>
                                    </td>
                                    <td class="td-bold"><%= inv.getMonthLabel() %></td>
                                    <td><strong style="color:#1e3a5f"><%= String.format("%,.0f", inv.getTotalAmount()) %>đ</strong></td>
                                    <td><span class="badge <%= badgeClass %>"><%= inv.getStatus() %></span></td>
                                    <td>
                                        <button class="btn-view" onclick="toggleDetail('<%= rowId %>')">
                                            <i class="ti ti-chevron-down"></i> Chi tiết
                                        </button>
                                        <form action="ManageInvoiceServlet" method="POST" style="display:inline">
                                            <input type="hidden" name="action" value="markPaid">
                                            <input type="hidden" name="billId" value="<%= inv.getBillId() %>">
                                            <input type="hidden" name="paid" value="<%= !inv.isPaid() %>">
                                            <button type="submit" class="btn-icon" title="<%= inv.isPaid() ? "Đánh dấu chưa thanh toán" : "Đánh dấu đã thanh toán" %>">
                                                <i class="ti <%= inv.isPaid() ? "ti-rotate" : "ti-cash" %>"></i>
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                                <tr id="<%= rowId %>" class="detail-row" style="display:none;">
                                    <td colspan="6">
                                        <div class="detail-inner">
                                            <table class="detail-table">
                                                <thead>
                                                    <tr><th>Dịch vụ</th><th>Số lượng</th><th>Đơn giá</th><th>Thành tiền</th><th style="width:40px"></th></tr>
                                                </thead>
                                                <tbody>
                                                    <% if (inv.getDetails() != null && !inv.getDetails().isEmpty()) {
                                                for (BillDetailItem d : inv.getDetails()) { %>
                                                    <tr>
                                                        <td><%= d.getServiceName() %></td>
                                                        <td><%= d.getQuantity() %> <%= d.getUnit() %></td>
                                                        <td><%= String.format("%,.0f", d.getUnitPrice()) %>đ</td>
                                                        <td><strong><%= String.format("%,.0f", d.getAmount()) %>đ</strong></td>
                                                        <td>
                                                            <form action="ManageInvoiceServlet" method="POST" onsubmit="return confirm('Xóa dòng dịch vụ này khỏi hóa đơn?');">
                                                                <input type="hidden" name="action" value="deleteDetail">
                                                                <input type="hidden" name="detailId" value="<%= d.getDetailId() %>">
                                                                <input type="hidden" name="billId" value="<%= inv.getBillId() %>">
                                                                <button type="submit" class="btn-icon btn-tiny" title="Xóa dòng"><i class="ti ti-trash"></i></button>
                                                            </form>
                                                        </td>
                                                    </tr>
                                                    <% } } else { %>
                                                    <tr><td colspan="5" style="text-align:center;color:#94a3b8;font-style:italic">Chưa có chi tiết dịch vụ.</td></tr>
                                                    <% } %>
                                                </tbody>
                                            </table>

                                            <!-- THÊM DÒNG DỊCH VỤ -->
                                            <form action="ManageInvoiceServlet" method="POST" class="add-line-form" onsubmit="return fillUnitPrice(this);">
                                                <input type="hidden" name="action" value="addDetail">
                                                <input type="hidden" name="billId" value="<%= inv.getBillId() %>">
                                                <div class="form-group">
                                                    <label>Dịch vụ</label>
                                                    <select name="serviceTypeId" class="svc-select" onchange="syncUnitPrice(this)" required>
                                                        <% if (serviceTypeList != null) for (ServiceType st : serviceTypeList) { %>
                                                        <option value="<%= st.getServiceTypeId() %>" data-price="<%= st.getUnitPrice() %>" data-unit="<%= st.getUnit() %>"><%= st.getServiceName() %></option>
                                                        <% } %>
                                                    </select>
                                                </div>
                                                <div class="form-group">
                                                    <label>Số lượng</label>
                                                    <input type="number" name="quantity" step="0.01" min="0.01" value="1" required>
                                                </div>
                                                <div class="form-group">
                                                    <label>Đơn giá</label>
                                                    <input type="number" name="unitPrice" step="0.01" min="0" class="price-input" required>
                                                </div>
                                                <div class="form-group">
                                                    <label>Ghi chú</label>
                                                    <input type="text" name="note" placeholder="VD: 20 m3 nước">
                                                </div>
                                                <button type="submit" class="btn btn-primary btn-tiny"><i class="ti ti-plus"></i> Thêm</button>
                                            </form>

                                            <% if (canDeleteBill) { %>
                                            <div class="row-actions">
                                                <form action="ManageInvoiceServlet" method="POST" onsubmit="return confirm('Xóa toàn bộ hóa đơn này? Hành động không thể hoàn tác.');">
                                                    <input type="hidden" name="action" value="deleteBill">
                                                    <input type="hidden" name="billId" value="<%= inv.getBillId() %>">
                                                    <button type="submit" class="btn btn-danger btn-tiny"><i class="ti ti-trash"></i> Xóa hóa đơn</button>
                                                </form>
                                            </div>
                                            <% } %>
                                        </div>
                                    </td>
                                </tr>
                                <% } } else { %>
                                <tr><td colspan="6"><div class="empty-state"><i class="ti ti-receipt-off"></i><p>Chưa có hóa đơn nào được gửi.</p></div></td></tr>
                                                <% } %>
                            </tbody>
                        </table></div>
                    </div>

                    <!-- TẠO HÓA ĐƠN MỚI -->
                    <div class="form-card">
                        <h3><i class="ti ti-send" style="color:#2563eb"></i> Lập & gửi hóa đơn mới</h3>
                        <form action="ManageInvoiceServlet" method="POST">
                            <input type="hidden" name="action" value="createBill">
                            <div class="form-group" style="margin-bottom:12px">
                                <label>Căn hộ</label>
                                <select name="apartmentId" required>
                                    <% if (apartmentList != null) for (Apartment a : apartmentList) {
                                        boolean hasTenant = a.getTenantName() != null && !"Trống".equals(a.getTenantName());
                                        String who = hasTenant ? "Thuê: " + a.getTenantName() : "Chủ: " + a.getOwnerName();
                                    %>
                                    <option value="<%= a.getId() %>"><%= a.getRoomNumber() %> — <%= who %></option>
                                    <% } %>
                                </select>
                            </div>
                            <div class="form-group" style="margin-bottom:12px">
                                <label>Tháng</label>
                                <select name="billMonth" required>
                                    <% for (int m = 1; m <= 12; m++) { %>
                                    <option value="<%= m %>" <%= m == java.time.LocalDate.now().getMonthValue() ? "selected" : "" %>>Tháng <%= m %></option>
                                    <% } %>
                                </select>
                            </div>
                            <div class="form-group" style="margin-bottom:16px">
                                <label>Năm</label>
                                <input type="number" name="billYear" value="<%= java.time.LocalDate.now().getYear() %>" min="2000" max="2100" required>
                            </div>
                            <button type="submit" class="btn-submit"><i class="ti ti-send"></i> Tạo & gửi hóa đơn</button>
                        </form>
                        <p style="font-size:11px;color:#94a3b8;margin-top:12px">
                            Sau khi tạo, khung chi tiết của hóa đơn sẽ <strong>tự mở ra</strong> ở bảng bên trái
                            để bạn thêm ngay từng dòng dịch vụ (nước, điện, gửi xe, phí quản lý...).
                        </p>
                    </div>
                </div>
            </div>

            <div class="footer">PRJ301 --- Nhóm: Thịnh | Cường | Việt | Bách</div>
        </div>

        <script>
            function toggleDetail(rowId) {
                var row = document.getElementById(rowId);
                row.style.display = (row.style.display === 'none' || row.style.display === '') ? 'table-row' : 'none';
            }
            // Khi chọn 1 dịch vụ, tự điền đơn giá mặc định của dịch vụ đó (nhân viên vẫn sửa được nếu cần)
            function syncUnitPrice(selectEl) {
                var opt = selectEl.options[selectEl.selectedIndex];
                var price = opt.getAttribute('data-price');
                var priceInput = selectEl.closest('.add-line-form').querySelector('.price-input');
                priceInput.value = price;
            }
            function fillUnitPrice(formEl) {
                var priceInput = formEl.querySelector('.price-input');
                if (!priceInput.value) {
                    syncUnitPrice(formEl.querySelector('.svc-select'));
                }
                return true;
            }
            // Hóa đơn vừa tạo/vừa thêm-xóa dịch vụ/vừa đổi trạng thái ở lượt submit trước đó
            // (nếu có) — tự mở khung chi tiết + cuộn tới để không phải tự đi tìm nút "Chi tiết".
            var autoOpenBillId = <%= newBillId != null ? newBillId : "null" %>;

            document.addEventListener('DOMContentLoaded', function () {
                document.querySelectorAll('.svc-select').forEach(function (sel) {
                    syncUnitPrice(sel);
                });

                if (autoOpenBillId !== null) {
                    var row = document.getElementById('inv-detail-' + autoOpenBillId);
                    if (row) {
                        row.style.display = 'table-row';
                        row.scrollIntoView({behavior: 'smooth', block: 'center'});
                        row.style.transition = 'background-color 0.3s';
                        row.style.backgroundColor = '#eff6ff';
                        setTimeout(function () {
                            row.style.backgroundColor = '';
                        }, 1600);
                    }
                }
            });
        </script>
    </body>
</html>
