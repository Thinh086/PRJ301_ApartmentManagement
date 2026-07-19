<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="model.Invoice"%>
<%@page import="model.BillDetailItem"%>
<%@page import="model.Request"%>
<%@page import="model.VehicleRegistration"%>
<%@page import="model.MoveRegistration"%>
<%@page import="model.User"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Dashboard Cư Dân</title>
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@tabler/icons-webfont@2.44.0/tabler-icons.min.css">
        <link rel="stylesheet" href="shared.css">
        <style>
            .welcome-banner {
                background: linear-gradient(135deg, #0d9488 0%, #0891b2 100%);
                border-radius: 14px;
                padding: 24px 28px;
                margin-bottom: 24px;
                display: flex;
                align-items: center;
                justify-content: space-between;
            }
            .welcome-banner h2 {
                color: #fff;
                font-size: 18px;
                font-weight: 600;
                margin-bottom: 4px;
            }
            .welcome-banner p  {
                color: rgba(255,255,255,0.65);
                font-size: 13px;
            }
            .welcome-icon {
                font-size: 52px;
                color: rgba(255,255,255,0.15);
            }

            .layout {
                display: grid;
                grid-template-columns: 1fr 380px;
                gap: 20px;
                align-items: start;
            }

            /* Tab buttons */
            .tab-group {
                display: flex;
                gap: 6px;
                margin-bottom: 16px;
            }
            .tab-btn {
                padding: 7px 16px;
                border-radius: 7px;
                border: 1px solid #e2e8f0;
                background: #f8fafc;
                color: #64748b;
                font-size: 13px;
                font-weight: 500;
                cursor: pointer;
                display: flex;
                align-items: center;
                gap: 6px;
                transition: all 0.15s;
            }
            .tab-btn:hover {
                border-color: #2563eb;
                color: #2563eb;
                background: #eff6ff;
            }
            .tab-btn.active-tab {
                background: #2563eb;
                color: #fff;
                border-color: #2563eb;
            }
            .tab-btn i {
                font-size: 15px;
            }

            .form-panel {
                display: none;
            }
            .form-panel.active {
                display: block;
            }

            /* Form inside card */
            .res-form .form-group {
                margin-bottom: 13px;
            }
            .res-form label {
                font-size: 12px;
                font-weight: 600;
                color: #475569;
                display: block;
                margin-bottom: 5px;
            }
            .res-form input, .res-form textarea {
                width: 100%;
                padding: 9px 12px;
                border: 1px solid #e2e8f0;
                border-radius: 7px;
                font-size: 13px;
                font-family: inherit;
                color: #1e293b;
                box-sizing: border-box;
                transition: border 0.15s;
            }
            .res-form input:focus, .res-form textarea:focus {
                border-color: #2563eb;
                outline: none;
                box-shadow: 0 0 0 3px rgba(37,99,235,0.08);
            }
            .res-form textarea {
                resize: vertical;
                min-height: 72px;
            }
            .btn-submit-res {
                width: 100%;
                padding: 11px;
                border: none;
                border-radius: 8px;
                font-size: 14px;
                font-weight: 600;
                cursor: pointer;
                margin-top: 4px;
                display: flex;
                align-items: center;
                justify-content: center;
                gap: 7px;
                transition: all 0.15s;
            }
            .btn-repair  {
                background: #2563eb;
                color: #fff;
            }
            .btn-repair:hover  {
                background: #1d4ed8;
            }
            .btn-parking {
                background: #d97706;
                color: #fff;
            }
            .btn-parking:hover {
                background: #b45309;
            }
            .btn-moving  {
                background: #0d9488;
                color: #fff;
            }
            .btn-moving:hover  {
                background: #0f766e;
            }

            /* Detail row */
            .detail-row td {
                padding: 0 !important;
            }
            .detail-inner {
                padding: 12px 16px;
                background: #f8faff;
                border-top: 1px solid #e8ecf0;
            }
            .detail-inner table {
                margin: 0;
                border: none;
            }
            .detail-inner th {
                background: #eff6ff;
                color: #1e3a5f;
                text-transform: uppercase;
                font-size: 10px;
                letter-spacing: 0.5px;
                padding: 8px 12px;
                border-bottom: 1px solid #e8ecf0;
            }
            .detail-inner td {
                padding: 8px 12px;
                font-size: 12px;
                color: #475569;
                border-bottom: 1px solid #f1f5f9;
            }
            .detail-inner tr:last-child td {
                border-bottom: none;
            }
            .btn-view {
                padding: 4px 12px;
                border-radius: 5px;
                border: 1px solid #bfdbfe;
                background: #eff6ff;
                color: #2563eb;
                font-size: 11px;
                font-weight: 600;
                cursor: pointer;
                transition: all 0.15s;
            }
            .btn-view:hover {
                background: #2563eb;
                color: #fff;
            }
            .time-hint {
                font-size: 11px;
                color: #94a3b8;
                margin-top: 4px;
                display: flex;
                align-items: center;
                gap: 4px;
            }
        </style>
        <script>
            function switchForm(formId, btn) {
                document.querySelectorAll('.form-panel').forEach(p => p.classList.remove('active'));
                document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active-tab'));
                document.getElementById(formId).classList.add('active');
                btn.classList.add('active-tab');
            }
            function toggleDetail(rowId) {
                const row = document.getElementById(rowId);
                const isHidden = row.style.display === 'none' || row.style.display === '';
                row.style.display = isHidden ? 'table-row' : 'none';
            }
        </script>
    </head>
    <body>
        <%
            User currentUser = (User) session.getAttribute("user");
            String fullName = (currentUser != null) ? currentUser.getFullName() : "Cư Dân";
            String initials = fullName.length() >= 2
                ? fullName.substring(fullName.lastIndexOf(" ")+1, fullName.lastIndexOf(" ")+2) + fullName.substring(0,1)
                : "CD";
        %>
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
            <a href="ManageRegistrationServlet" class="sb-item"><i class="ti ti-car"></i> Đăng ký xe &amp; chuyển đồ</a>
            <a href="TrackProgressServlet" class="sb-item"><i class="ti ti-chart-line"></i> Theo dõi tiến độ</a>
            <a href="EmployeeTaskServlet" class="sb-item"><i class="ti ti-users"></i> Nhân viên</a>
            <a href="ResidentServlet" class="sb-item active"><i class="ti ti-user"></i> Dashboard Cư Dân</a>
            <div class="sb-bottom">
                <div class="sb-user">
                    <div class="sb-avatar"><%= initials %></div>
                    <div>
                        <div class="sb-uname"><%= fullName %></div>
                        <div class="sb-urole">Cư dân tòa nhà</div>
                    </div>
                </div>
                <a href="LogoutServlet" class="sb-item" style="margin-top:8px"><i class="ti ti-logout"></i> Đăng xuất</a>
            </div>
        </div>

        <div class="main">
            <div class="topbar">
                <div class="topbar-title"><i class="ti ti-user"></i> Dashboard Cư Dân</div>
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

                <div class="welcome-banner">
                    <div>
                        <h2>Xin chào, <%= fullName %>!</h2>
                        <p>Chào mừng bạn đến với hệ thống tương tác cư dân tòa nhà</p>
                    </div>
                    <div class="welcome-icon"><i class="ti ti-home-2"></i></div>
                </div>

                <%
                    List<Invoice> invoiceList = (List<Invoice>) request.getAttribute("invoiceList");
                    int totalBills = invoiceList != null ? invoiceList.size() : 0;
                    int unpaidCount = 0;
                    double totalDebt = 0;
                    if (invoiceList != null) for (Invoice iv : invoiceList) {
                        if (!iv.isPaid()) { unpaidCount++; totalDebt += iv.getTotalAmount(); }
                    }
                %>
                <div class="stats">
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Tổng hóa đơn</span><div class="stat-icon icon-navy"><i class="ti ti-receipt"></i></div></div>
                        <div class="stat-num"><%= totalBills %></div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Chưa thanh toán</span><div class="stat-icon icon-amber"><i class="ti ti-alert-circle"></i></div></div>
                        <div class="stat-num"><%= unpaidCount %></div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Tổng nợ</span><div class="stat-icon icon-red"><i class="ti ti-coin"></i></div></div>
                        <div class="stat-num" style="font-size:18px"><%= totalDebt > 0 ? String.format("%,.0f", totalDebt) + "đ" : "0đ" %></div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-top"><span class="stat-lbl">Đã thanh toán</span><div class="stat-icon icon-green"><i class="ti ti-circle-check"></i></div></div>
                        <div class="stat-num"><%= totalBills - unpaidCount %></div>
                    </div>
                </div>

                <div class="layout">
                    <!-- BẢNG HÓA ĐƠN -->
                    <div class="card">
                        <div class="card-header">
                            <div class="card-header-title"><i class="ti ti-receipt"></i> Chi tiết phí dịch vụ hàng tháng</div>
                        </div>
                        <div class="table-wrap"><table>
                            <thead>
                                <tr>
                                    <th style="width:100px">Tháng</th>
                                    <th>Tổng tiền</th>
                                    <th style="width:140px">Trạng thái</th>
                                    <th style="width:80px">Chi tiết</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% if (invoiceList != null && !invoiceList.isEmpty()) {
                                    int idx = 0;
                                    for (Invoice inv : invoiceList) {
                                        idx++;
                                        String rowId = "bill-detail-" + idx;
                                        String badgeClass = inv.isPaid() ? "badge-done" : "badge-pending";
                                %>
                                <tr>
                                    <td class="td-bold"><%= inv.getMonthLabel() %></td>
                                    <td><strong style="color:#1e3a5f"><%= String.format("%,.0f", inv.getTotalAmount()) %>đ</strong></td>
                                    <td><span class="badge <%= badgeClass %>"><%= inv.getStatus() %></span></td>
                                    <td>
                                        <button class="btn-view" onclick="toggleDetail('<%= rowId %>')">
                                            <i class="ti ti-chevron-down"></i> Xem
                                        </button>
                                    </td>
                                </tr>
                                <tr id="<%= rowId %>" class="detail-row" style="display:none;">
                                    <td colspan="4">
                                        <div class="detail-inner">
                                            <table>
                                                <thead>
                                                    <tr><th>Dịch vụ</th><th>Số lượng</th><th>Đơn giá</th><th>Thành tiền</th></tr>
                                                </thead>
                                                <tbody>
                                                    <% if (inv.getDetails() != null && !inv.getDetails().isEmpty()) {
                                                for (BillDetailItem d : inv.getDetails()) { %>
                                                    <tr>
                                                        <td><%= d.getServiceName() %></td>
                                                        <td><%= d.getQuantity() %> <%= d.getUnit() %></td>
                                                        <td><%= String.format("%,.0f", d.getUnitPrice()) %>đ</td>
                                                        <td><strong><%= String.format("%,.0f", d.getAmount()) %>đ</strong></td>
                                                    </tr>
                                                    <% } } else { %>
                                                    <tr><td colspan="4" style="text-align:center;color:#94a3b8;font-style:italic">Chưa có chi tiết dịch vụ.</td></tr>
                                                    <% } %>
                                                </tbody>
                                            </table>
                                        </div>
                                    </td>
                                </tr>
                                <% } } else { %>
                                <tr><td colspan="4"><div class="empty-state"><i class="ti ti-receipt-off"></i><p>Chưa có hóa đơn nào.</p></div></td></tr>
                                                <% } %>
                            </tbody>
                        </table></div>
                    </div>

                    <!-- FORM GỬI YÊU CẦU -->
                    <div class="card" style="padding:20px;">
                        <div class="card-header" style="padding:0 0 14px 0;border-bottom:1px solid #f1f5f9;margin-bottom:16px">
                            <div class="card-header-title"><i class="ti ti-send"></i> Gửi yêu cầu / Đăng ký</div>
                        </div>

                        <div class="tab-group">
                            <button class="tab-btn active-tab" onclick="switchForm('form-repair', this)">
                                <i class="ti ti-tool"></i> Sửa chữa
                            </button>
                            <button class="tab-btn" onclick="switchForm('form-parking', this)">
                                <i class="ti ti-car"></i> Gửi xe
                            </button>
                            <button class="tab-btn" onclick="switchForm('form-moving', this)">
                                <i class="ti ti-truck"></i> Chuyển đồ
                            </button>
                        </div>

                        <div id="form-repair" class="form-panel active res-form">
                            <form action="ResidentServlet" method="POST">
                                <input type="hidden" name="action" value="repair">
                                <div class="form-group">
                                    <label>Tiêu đề sửa chữa</label>
                                    <input type="text" name="title" placeholder="VD: Sửa bóng đèn phòng khách bị hỏng" required>
                                </div>
                                <div class="form-group">
                                    <label>Mô tả chi tiết vị trí / thiết bị</label>
                                    <textarea name="description" rows="3" placeholder="Nhập tình trạng chi tiết..." required></textarea>
                                </div>
                                <button type="submit" class="btn-submit-res btn-repair"><i class="ti ti-send"></i> Gửi yêu cầu sửa chữa</button>
                            </form>
                        </div>

                        <div id="form-parking" class="form-panel res-form">
                            <form action="ResidentServlet" method="POST">
                                <input type="hidden" name="action" value="parking">
                                <div class="form-group">
                                    <label>Loại xe</label>
                                    <select name="vehicleType" required>
                                        <option value="">-- Chọn loại xe --</option>
                                        <option value="Xe máy">Xe máy</option>
                                        <option value="Ô tô">Ô tô</option>
                                        <option value="Xe đạp">Xe đạp</option>
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label>Biển số xe</label>
                                    <input type="text" name="licensePlate" placeholder="VD: 29X1-12345">
                                </div>
                                <button type="submit" class="btn-submit-res btn-parking"><i class="ti ti-car"></i> Đăng ký gửi xe</button>
                            </form>
                            <% List<VehicleRegistration> myVehicleRegs = (List<VehicleRegistration>) request.getAttribute("myVehicleRegs"); %>
                            <% if (myVehicleRegs != null && !myVehicleRegs.isEmpty()) { %>
                            <div class="table-wrap"><table style="width:100%;margin-top:16px;font-size:12px">
                                <thead><tr><th>Loại xe</th><th>Biển số</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                                <tbody>
                                    <% for (VehicleRegistration v : myVehicleRegs) { %>
                                    <tr>
                                        <td><%= v.getVehicleType() %></td>
                                        <td><%= v.getLicensePlate() != null ? v.getLicensePlate() : "—" %></td>
                                        <td><span class="badge"><%= v.getStatus() %></span></td>
                                        <td>
                                            <% if ("Chờ duyệt".equals(v.getStatus()) || "Đã duyệt".equals(v.getStatus())) { %>
                                            <form action="ResidentServlet" method="POST" style="display:inline" onsubmit="return confirm('Hủy đăng ký trông xe này?');">
                                                <input type="hidden" name="action" value="cancelVehicle">
                                                <input type="hidden" name="regId" value="<%= v.getRegId() %>">
                                                <button type="submit" class="btn-reject" style="border:none;border-radius:6px;padding:4px 8px;font-size:11px;cursor:pointer;color:#fff;background:#dc2626"><i class="ti ti-x"></i> Hủy</button>
                                            </form>
                                            <% } else { %>—<% } %>
                                        </td>
                                    </tr>
                                    <% } %>
                                </tbody>
                            </table></div>
                            <% } %>
                        </div>

                        <div id="form-moving" class="form-panel res-form">
                            <form action="ResidentServlet" method="POST">
                                <input type="hidden" name="action" value="moving">
                                <div class="form-group">
                                    <label>Hình thức chuyển</label>
                                    <select name="moveType" required>
                                        <option value="">-- Chọn --</option>
                                        <option value="Vào">Chuyển đồ vào</option>
                                        <option value="Ra">Chuyển đồ ra</option>
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label>Ngày chuyển</label>
                                    <input type="date" name="moveDate" min="<%= java.time.LocalDate.now() %>" required>
                                </div>
                                <div class="form-group">
                                    <label>Chọn khung giờ</label>
                                    <input type="time" name="moveTime" required>
                                    <div class="time-hint"><i class="ti ti-clock"></i> Quy định: 08:00 – 18:00</div>
                                </div>
                                <div class="form-group">
                                    <label>Danh sách đồ đạc dự kiến</label>
                                    <textarea name="description" rows="3" placeholder="VD: 1 tủ quần áo, 1 giường gỗ..." required></textarea>
                                </div>
                                <button type="submit" class="btn-submit-res btn-moving"><i class="ti ti-truck"></i> Đăng ký lịch chuyển đồ</button>
                            </form>
                            <% List<MoveRegistration> myMoveRegs = (List<MoveRegistration>) request.getAttribute("myMoveRegs"); %>
                            <% if (myMoveRegs != null && !myMoveRegs.isEmpty()) { %>
                            <div class="table-wrap"><table style="width:100%;margin-top:16px;font-size:12px">
                                <thead><tr><th>Hình thức</th><th>Ngày</th><th>Giờ</th><th>Trạng thái</th></tr></thead>
                                <tbody>
                                    <% for (MoveRegistration m : myMoveRegs) { %>
                                    <tr>
                                        <td><%= m.getMoveType() %></td>
                                        <td><%= m.getMoveDate() %></td>
                                        <td><%= m.getTimeSlot() != null ? m.getTimeSlot() : "—" %></td>
                                        <td><span class="badge"><%= m.getStatus() %></span></td>
                                    </tr>
                                    <% } %>
                                </tbody>
                            </table></div>
                            <% } %>
                        </div>
                    </div>
                </div>

                <%
                    List<Request> myRepairProgress = (List<Request>) request.getAttribute("myRepairProgress");
                %>
                <div class="card" style="margin-top:20px">
                    <div class="card-header">
                        <div class="card-header-title"><i class="ti ti-tool"></i> Tiến độ sửa chữa của căn hộ tôi</div>
                    </div>
                    <div class="table-wrap"><table>
                        <thead>
                            <tr>
                                <th style="width:40px">ID</th>
                                <th>Tiêu đề</th>
                                <th style="width:115px">Trạng thái</th>
                                <th style="width:140px">Nhân viên xử lý</th>
                                <th>Cập nhật mới nhất</th>
                                <th style="width:130px">Ngày gửi</th>
                            </tr>
                        </thead>
                        <tbody>
                            <%
                                if (myRepairProgress != null && !myRepairProgress.isEmpty()) {
                                    for (Request req : myRepairProgress) {
                                        String bc;
                                        switch (req.getStatus()) {
                                            case "Đang xử lý": bc = "badge-processing"; break;
                                            case "Đã duyệt":   bc = "badge-approved";   break;
                                            case "Hoàn thành":
                                            case "Đã hoàn thành": bc = "badge-done";    break;
                                            case "Từ chối":    bc = "badge-reject";     break;
                                            default:            bc = "badge-pending";    break;
                                        }
                            %>
                            <tr>
                                <td class="td-id"><%= req.getRequestId() %></td>
                                <td class="td-bold"><%= req.getTitle() %></td>
                                <td><span class="badge <%= bc %>"><%= req.getStatus() %></span></td>
                                <td><span class="emp-name"><%= req.getAssignedEmployeeName() %></span></td>
                                <td>
                                    <% if (req.getLatestProgress() != null) { %>
                                    <div class="progress-note"><i class="ti ti-message" style="font-size:11px;margin-right:4px"></i><%= req.getLatestProgress() %></div>
                                        <% } else { %>
                                    <span style="color:#94a3b8;font-size:12px;font-style:italic">Chưa có cập nhật</span>
                                    <% } %>
                                </td>
                                <td style="color:#94a3b8;font-size:12px"><%= req.getCreatedAt() %></td>
                            </tr>
                            <% } } else { %>
                            <tr><td colspan="6"><div class="empty-state"><i class="ti ti-tool"></i><p>Bạn chưa gửi yêu cầu sửa chữa nào. Khi có yêu cầu, tiến độ xử lý sẽ hiển thị tại đây.</p></div></td></tr>
                                            <% } %>
                        </tbody>
                    </table></div>
                </div>
            </div>

            <div class="footer">PRJ301 — Nhóm: Thịnh | Cường | Việt | Bách</div>
        </div>
    </body>
</html>
