<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<style>
    .sidebar-menu li:nth-child(1) { 
        background: #34495e; 
        border-radius: 5px; 
    }
    .sidebar-menu li:nth-child(1) a { 
        color: #fff; 
        padding-left: 10px; 
    }
</style>

<div class="container-fluid">

    <!-- THÊM MỚI: thông báo thêm chỗ đỗ thành công -->
    <c:if test="${param.success == 'spot_added'}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="fas fa-check-circle"></i> Thêm chỗ đỗ mới thành công!
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <!-- Thống kê tổng quan -->
    <div class="row mb-4">
        <!-- Tổng số chỗ -->
        <div class="col-md-3 mb-3">
            <div class="card stat-card bg-blue p-4">
                <div class="d-flex justify-content-between align-items-center">
                    <div>
                        <h6 class="text-uppercase mb-1">Tổng số chỗ</h6>
                        <h2 class="mb-0 font-weight-bold">${totalSpots}</h2>
                    </div>
                    <i class="fas fa-layer-group card-icon"></i>
                </div>
            </div>
        </div>

        <!-- Chỗ trống -->
        <div class="col-md-3 mb-3">
            <div class="card stat-card bg-green p-4">
                <div class="d-flex justify-content-between align-items-center">
                    <div>
                        <h6 class="text-uppercase mb-1">Chỗ trống</h6>
                        <h2 class="mb-0 font-weight-bold">${emptySpots}</h2>
                    </div>
                    <i class="fas fa-parking card-icon"></i>
                </div>
            </div>
        </div>

        <!-- Chỗ đã đầy / không khả dụng -->
        <div class="col-md-3 mb-3">
            <div class="card stat-card bg-orange p-4">
                <div class="d-flex justify-content-between align-items-center">
                    <div>
                        <h6 class="text-uppercase mb-1">Đã đầy / đã đặt</h6>
                        <h2 class="mb-0 font-weight-bold">${unavailableSpots}</h2>
                    </div>
                    <i class="fas fa-ban card-icon"></i>
                </div>
            </div>
        </div>

        <!-- Xe đang gửi -->
        <div class="col-md-3 mb-3">
            <div class="card stat-card bg-blue p-4">
                <div class="d-flex justify-content-between align-items-center">
                    <div>
                        <h6 class="text-uppercase mb-1">Xe đang gửi</h6>
                        <h2 class="mb-0 font-weight-bold">${parkedCount}</h2>
                    </div>
                    <i class="fas fa-car card-icon"></i>
                </div>
            </div>
        </div>
    </div>

    <!-- Doanh thu hôm nay -->
    <c:if test="${sessionScope.account.role.roleID == 1}">
        <div class="row mb-4">
            <div class="col-md-12">
                <div class="card stat-card bg-orange p-4">
                    <div class="d-flex justify-content-between align-items-center">
                        <div>
                            <h6 class="text-uppercase mb-1">Doanh thu hôm nay</h6>
                            <h2 class="mb-0 font-weight-bold">
                                <fmt:formatNumber value="${todayRevenue}" type="number" groupingUsed="true"/> VNĐ
                            </h2>
                        </div>
                        <i class="fas fa-money-bill-wave card-icon"></i>
                    </div>
                </div>
            </div>
        </div>
    </c:if>

    <div class="row">
        <!-- Danh sách xe đang gửi -->
        <div class="col-md-8 mb-4">
            <div class="card shadow-sm border-0 h-100">
                <div class="card-header bg-white py-3 border-bottom d-flex justify-content-between align-items-center">
                    <h5 class="m-0 font-weight-bold text-dark">
                        <i class="fas fa-list text-primary"></i> Danh Sách Xe Đang Trong Bãi
                    </h5>
                    <c:if test="${sessionScope.account.role.roleID == 1 || sessionScope.account.role.roleID == 2}">
                        <a href="check-in-out" class="btn btn-sm btn-outline-primary">Quản lý Ra/Vào</a>
                    </c:if>
                </div>

                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover table-striped mb-0 text-center">
                            <thead class="table-light">
                                <tr>
                                    <th>STT</th>
                                    <th>Biển Số Xe</th>
                                    <th>Vị Trí Đỗ</th>
                                    <th>Thời Gian Vào</th>
                                    <th>Trạng Thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${not empty parkedVehicles}">
                                        <c:forEach items="${parkedVehicles}" var="v" varStatus="loop">
                                            <tr>
                                                <td>${loop.index + 1}</td>
                                                <td class="fw-bold text-primary">${v.licensePlate}</td>
                                                <td><span class="badge bg-secondary">${v.spotName}</span></td>
                                                <td><fmt:formatDate value="${v.timeIn}" pattern="dd/MM/yyyy HH:mm:ss" /></td>
                                                <td><span class="badge bg-success">Đang Gửi</span></td>
                                            </tr>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <tr>
                                            <td colspan="5" class="py-4 text-muted">Hiện tại không có xe nào trong bãi.</td>
                                        </tr>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>

        <!-- Chỗ đỗ mới thêm -->
        <div class="col-md-4 mb-4">
            <div class="card shadow-sm border-0 h-100">
                <div class="card-header bg-white py-3 border-bottom d-flex justify-content-between align-items-center">
                    <h5 class="m-0 font-weight-bold text-dark">
                        <i class="fas fa-plus-circle text-success"></i> Chỗ Đỗ Mới Thêm
                    </h5>
                    <c:if test="${sessionScope.account.role.roleID == 1}">
                        <a href="add-spot" class="btn btn-sm btn-success">
                            <i class="fas fa-plus"></i> Thêm mới
                        </a>
                    </c:if>
                </div>

                <div class="card-body">
                    <c:choose>
                        <c:when test="${not empty newestSpots}">
                            <ul class="list-group list-group-flush">
                                <c:forEach items="${newestSpots}" var="s">
                                    <li class="list-group-item d-flex justify-content-between align-items-center">
                                        <div>
                                            <div class="fw-bold">${s.spotName}</div>
                                            <small class="text-muted">${s.type} - Zone ${s.zoneID}</small>
                                        </div>
                                        <span class="badge bg-info">${s.status}</span>
                                    </li>
                                </c:forEach>
                            </ul>
                        </c:when>
                        <c:otherwise>
                            <div class="text-muted">Chưa có dữ liệu chỗ đỗ mới thêm.</div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />