<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Đăng nhập - Quản lý bãi đỗ xe thông minh</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        .login-card {
            background: rgba(255, 255, 255, 0.9);
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.2);
            padding: 40px;
            width: 100%;
            max-width: 400px;
            backdrop-filter: blur(10px);
        }
        .login-title {
            color: #333;
            font-weight: 700;
            margin-bottom: 30px;
            text-align: center;
        }
        .btn-login {
            background: #764ba2;
            border: none;
            width: 100%;
            padding: 12px;
            font-weight: 600;
            margin-top: 15px;
        }
        .btn-login:hover {
            background: #667eea;
        }
        .error-msg {
            color: #dc3545;
            font-size: 0.9rem;
            text-align: center;
            margin-bottom: 15px;
        }
        .success-msg {
            color: #198754;
            font-size: 0.9rem;
            text-align: center;
            margin-bottom: 15px;
        }
        .extra-links a {
            text-decoration: none;
            font-size: 0.9rem;
        }
    </style>
</head>

<body>
    <div class="login-card">
        <h2 class="login-title">🚗 Smart Parking</h2>

        <% if (request.getAttribute("error") != null) { %>
            <div class="error-msg"><%= request.getAttribute("error") %></div>
        <% } %>

        <% if (request.getAttribute("success") != null) { %>
            <div class="success-msg"><%= request.getAttribute("success") %></div>
        <% } %>

        <form action="login" method="POST">
            <div class="mb-3">
                <label class="form-label">Tài khoản</label>
                <input type="text" class="form-control" name="username"
                       required placeholder="Nhập tài khoản">
            </div>

            <div class="mb-3">
                <label class="form-label">Mật khẩu</label>
                <input type="password" class="form-control" name="password"
                       required placeholder="Nhập mật khẩu">
            </div>

            <button type="submit" class="btn btn-primary btn-login">
                Đăng Nhập
            </button>
        </form>

        <!-- 🔥 THÊM PHẦN NÀY -->
        <div class="mt-3 text-center extra-links">
            <a href="register">Đăng ký</a> |
            <a href="forgot-password">Quên mật khẩu?</a>
        </div>

    </div>
</body>
</html>