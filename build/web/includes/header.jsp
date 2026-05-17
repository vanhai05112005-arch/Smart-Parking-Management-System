<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    // Bảo vệ các route cần đăng nhập
    if (session.getAttribute("account") == null) {
        response.sendRedirect("login");
        return;
    }
%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Smart Parking - Hệ thống Quản Lý Bãi Đỗ Xe</title>
        <!-- Bootstrap 5 CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
        <!-- FontAwesome 6 -->
        <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
        <!-- Custom CSS cho Dashboard -->
        <style>
            body {
                background-color: #f4f6f9;
                font-family: 'Inter', sans-serif;
                margin: 0;
                padding: 0;
            }
            /* Sidebar Styling */
            #sidebar {
                width: 260px;
                background: #2b3a4a;
                color: #fff;
                position: fixed;
                height: 100vh;
                top: 0;
                left: 0;
                transition: 0.3s;
                z-index: 1000;
            }
            .sidebar-header {
                padding: 20px;
                text-align: center;
                background: #1a252f;
                font-size: 1.2rem;
                font-weight: bold;
            }
            .sidebar-menu {
                list-style: none;
                padding: 0;
                margin: 0;
                margin-top: 15px;
            }
            .sidebar-menu li {
                padding: 10px 20px;
            }
            .sidebar-menu li a {
                color: #b8c7ce;
                text-decoration: none;
                display: flex;
                align-items: center;
                font-size: 1.05rem;
                transition: all 0.3s;
            }
            .sidebar-menu li a i {
                margin-right: 15px;
                width: 20px;
                text-align: center;
            }
            .sidebar-menu li a:hover, .sidebar-menu li.active a {
                color: #fff;
                background: #34495e;
                border-radius: 5px;
                padding-left: 10px;
            }
            /* Main Content Wrapper */
            #content {
                margin-left: 260px;
                padding: 20px;
                min-height: 100vh;
                transition: 0.3s;
            }
            /* Navbar Styling */
            .top-navbar {
                background: #fff;
                border-bottom: 1px solid #dee2e6;
                padding: 15px 20px;
                display: flex;
                justify-content: space-between;
                align-items: center;
                box-shadow: 0 2px 4px rgba(0,0,0,0.04);
                margin-bottom: 30px;
                border-radius: 8px;
            }
            .user-info {
                display: flex;
                align-items: center;
                gap: 10px;
                font-weight: 500;
            }
            .user-info img {
                width: 40px;
                height: 40px;
                border-radius: 50%;
                object-fit: cover;
            }
            /* Card Dashboard */
            .stat-card {
                border: none;
                border-radius: 12px;
                box-shadow: 0 4px 6px rgba(0,0,0,0.05);
                transition: transform 0.2s;
                color: white;
            }
            .stat-card:hover {
                transform: translateY(-5px);
            }
            .bg-blue {
                background: linear-gradient(45deg, #4e73df, #224ABE);
            }
            .bg-green {
                background: linear-gradient(45deg, #1cc88a, #13855c);
            }
            .bg-orange {
                background: linear-gradient(45deg, #f6c23e, #dda20a);
            }
            .card-icon {
                font-size: 3rem;
                opacity: 0.3;
            }
            /* Responsive Design */
            @media (max-width: 768px) {
                #sidebar {
                    left: -260px;
                }
                #sidebar.active {
                    left: 0;
                }
                #content {
                    margin-left: 0;
                    padding: 10px;
                }
                .top-navbar {
                    padding: 10px;
                    flex-direction: column;
                    align-items: flex-start;
                    gap: 10px;
                }
                .user-info {
                    width: 100%;
                    justify-content: flex-end;
                }
                /* Overlay khi mở sidebar trên mobile */
                #sidebar.active::after {
                    content: "";
                    position: fixed;
                    top: 0;
                    left: 260px;
                    width: 100vw;
                    height: 100vh;
                    background: rgba(0,0,0,0.5);
                    z-index: 999;
                }
            }
        </style>
    </head>
    <body>
        <!-- Sidebar Menu Left -->
        <nav id="sidebar">
            <div class="sidebar-header">
                <i class="fas fa-parking text-warning"></i> SMART PARKING
            </div>
            <ul class="sidebar-menu">
                <li>
                    <a href="dashboard"><i class="fas fa-tachometer-alt"></i> Tổng Quan</a>
                </li>

                <c:if test="${sessionScope.account.role.roleID == 1 || sessionScope.account.role.roleID == 2}">
                    <li>
                        <a href="map"><i class="fas fa-map-marked-alt"></i> Sơ Đồ Bãi Xe</a>
                    </li>
                    <li>
                        <a href="spots"><i class="fas fa-parking"></i> Quản Lý Vị Trí Đỗ</a>
                    </li>
                    <li>
                        <a href="check-in-out"><i class="fas fa-car-side"></i> Kiểm Soát Vé (Vào/Ra)</a>
                    </li>
                </c:if>

                <li>
                    <a href="booking"><i class="fas fa-calendar-alt"></i> Đặt Chỗ Trước</a>
                </li>

                <c:if test="${sessionScope.account != null}">
                    <li>
                        <a href="profile">
                            <i class="fas fa-user"></i> Thông tin cá nhân
                        </a>
                    </li>
                </c:if>

                <c:if test="${sessionScope.account != null
                              && sessionScope.account.role != null
                              && sessionScope.account.role.roleID == 1}">
                    <li>
                        <a href="manage-users"><i class="fas fa-users-cog"></i> Quản Lý Tài Khoản</a>
                    </li>
                    <li>
                        <a href="manage-zones">
                            <i class="fas fa-layer-group"></i> Quản Lý Khu Vực
                        </a>
                    </li>
                    <li>
                        <a href="manage-pricing">
                            <i class="fas fa-money-bill-wave"></i> Quản Lý Bảng Giá
                        </a>
                    </li>
                    <li>
                        <a href="payment"><i class="fas fa-chart-line"></i> Báo Cáo Doanh Thu</a>
                    </li>
                </c:if>
            </ul>
        </nav>

        <!-- Right Content Area -->
        <div id="content">
            <!-- Top Navigation (User Profile & Logout) -->
            <div class="top-navbar">
                <h4 class="m-0 text-dark">
                    <i class="fas fa-bars text-secondary" style="cursor: pointer;"></i> Bảng Điều Khiển
                </h4>
                <div class="user-info dropdown">
                    <span>Xin chào, <b class="text-primary">${sessionScope.account.fullName}</b></span>
                    <i class="fas fa-user-circle fa-2x text-secondary" type="button" data-bs-toggle="dropdown" aria-expanded="false"></i>
                    <ul class="dropdown-menu dropdown-menu-end">
                        <li>
                            <a class="dropdown-item" href="profile">
                                <i class="fas fa-user"></i> Hồ sơ cá nhân
                            </a>
                        </li>
                        <li>
                            <a class="dropdown-item" href="change-password">
                                <i class="fas fa-key"></i> Đổi mật khẩu
                            </a>
                        </li>
                        <c:if test="${sessionScope.account.role.roleID == 1}">
                            <li>
                                <a class="dropdown-item" href="manage-users">
                                    <i class="fas fa-users-cog"></i> Quản lý tài khoản
                                </a>
                            </li>
                            <li>
                                <a class="dropdown-item" href="manage-pricing">
                                    <i class="fas fa-money-bill-wave"></i> Quản lý bảng giá
                                </a>
                            </li>
                        </c:if>
                        <li><hr class="dropdown-divider"></li>
                        <li>
                            <a class="dropdown-item text-danger" href="logout">
                                <i class="fas fa-sign-out-alt"></i> Đăng xuất
                            </a>
                        </li>
                    </ul>
                </div>
            </div>