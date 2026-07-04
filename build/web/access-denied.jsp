<%-- 
    Document   : access-denied
    Created on : Jul 2, 2026, 9:57:10 PM
    Author     : Admin
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Không có quyền truy cập</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/@tabler/icons-webfont@2.44.0/tabler-icons.min.css">
<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body {
    font-family: 'Segoe UI', Arial, sans-serif; background: #f0f2f5;
    min-height: 100vh; display: flex; align-items: center; justify-content: center;
}
.box { text-align: center; }
.box i { font-size: 64px; color: #dc2626; }
.box h2 { margin-top: 16px; color: #1e293b; font-size: 20px; }
.box p { margin-top: 8px; color: #64748b; font-size: 13px; }
.box a {
    display: inline-block; margin-top: 20px; padding: 10px 20px;
    background: #2563eb; color: #fff; border-radius: 8px; text-decoration: none; font-size: 13px; font-weight: 600;
}
</style>
</head>
<body>
<div class="box">
    <i class="ti ti-shield-x"></i>
    <h2>Bạn không có quyền truy cập trang này</h2>
    <p>Tài khoản hiện tại không thuộc vai trò được phép sử dụng module này.</p>
    <a href="LoginServlet"><i class="ti ti-arrow-left"></i> Về trang phù hợp với tài khoản của tôi</a>
</div>
</body>
</html>
