<%-- 
    Document   : login
    Created on : Jul 2, 2026, 9:56:09 PM
    Author     : Admin
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Đăng Nhập - Hệ Thống Quản Lý Chung Cư</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@tabler/icons-webfont@2.44.0/tabler-icons.min.css">
<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body {
    font-family: 'Segoe UI', Arial, sans-serif;
    background: linear-gradient(135deg, #0f1f3d 0%, #1e3a5f 100%);
    min-height: 100vh; display: flex; align-items: center; justify-content: center;
}
.login-box {
    width: 380px; background: #fff; border-radius: 16px; padding: 36px 32px;
    box-shadow: 0 20px 50px rgba(0,0,0,0.25);
}
.login-icon {
    width: 56px; height: 56px; border-radius: 14px;
    background: linear-gradient(135deg,#2563eb,#1e3a5f);
    display: flex; align-items: center; justify-content: center;
    color: #fff; font-size: 26px; margin: 0 auto 14px;
}
.login-title { text-align: center; font-size: 17px; font-weight: 700; color: #1e293b; }
.login-sub { text-align: center; font-size: 12px; color: #94a3b8; margin-top: 4px; margin-bottom: 24px; }
.form-group { margin-bottom: 16px; }
.form-group label { display: block; font-size: 12px; font-weight: 600; color: #475569; margin-bottom: 6px; }
.form-group input {
    width: 100%; padding: 11px 12px; border: 1px solid #e2e8f0; border-radius: 8px;
    font-size: 14px; font-family: inherit; color: #1e293b;
}
.form-group input:focus { outline: none; border-color: #2563eb; box-shadow: 0 0 0 3px rgba(37,99,235,0.08); }
.btn-login {
    width: 100%; padding: 12px; border: none; border-radius: 8px;
    background: #2563eb; color: #fff; font-size: 14px; font-weight: 600;
    cursor: pointer; margin-top: 6px; transition: background 0.15s;
}
.btn-login:hover { background: #1d4ed8; }
.alert-error {
    background: #fef2f2; color: #dc2626; border: 1px solid #fecaca;
    padding: 10px 12px; border-radius: 8px; font-size: 12.5px; margin-bottom: 16px;
    display: flex; align-items: center; gap: 6px;
}
.footer-note { text-align: center; font-size: 11px; color: #94a3b8; margin-top: 20px; }
</style>
</head>
<body>
<div class="login-box">
    <div class="login-icon"><i class="ti ti-building"></i></div>
    <div class="login-title">Hệ Thống Quản Lý Chung Cư</div>
    <div class="login-sub">PRJ301 --- FPT University</div>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert-error"><i class="ti ti-alert-circle"></i> <%= request.getAttribute("error") %></div>
    <% } %>

    <form action="LoginServlet" method="POST">
        <div class="form-group">
            <label>Tên đăng nhập</label>
            <input type="text" name="username" placeholder="Nhập username" required autofocus>
        </div>
        <div class="form-group">
            <label>Mật khẩu</label>
            <input type="password" name="password" placeholder="Nhập mật khẩu" required>
        </div>
        <button type="submit" class="btn-login"><i class="ti ti-login"></i> Đăng nhập</button>
    </form>

    <div class="footer-note">Nhóm: Thịnh | Cường | Việt | Bách</div>
</div>
</body>
</html>

