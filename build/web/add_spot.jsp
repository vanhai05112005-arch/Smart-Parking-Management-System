<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container mt-4" style="max-width: 700px;">
    <div class="card shadow-sm border-0">
        <div class="card-header bg-success text-white">
            <h4 class="mb-0">
                <i class="fas fa-plus-circle"></i> Thêm chỗ đỗ mới
            </h4>
        </div>

        <div class="card-body">

            <!-- ERROR -->
            <c:if test="${error != null}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <form action="add-spot" method="POST">

                <!-- Khu vực -->
                <div class="mb-3">
                    <label class="form-label fw-bold">Khu vực</label>
                    <select name="zoneId" class="form-select" required>
                        <option value="">-- Chọn khu vực --</option>
                        <c:forEach items="${zones}" var="z">
                            <option value="${z.zoneID}">
                                ${z.zoneName} - ${z.description}
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <!-- Tên chỗ -->
                <div class="mb-3">
                    <label class="form-label fw-bold">Tên chỗ đỗ</label>
                    <input type="text" 
                           name="spotName" 
                           class="form-control text-uppercase"
                           placeholder="VD: A1, B10..."
                           pattern="[A-Za-z0-9]+"
                           title="Chỉ nhập chữ và số (VD: A1, B10)"
                           required>
                </div>

                <!-- Loại xe -->
                <div class="mb-3">
                    <label class="form-label fw-bold">Loại xe</label>
                    <select name="type" class="form-select" required>
                        <option value="">-- Chọn loại xe --</option>
                        <option value="Car">Car</option>
                        <option value="Motorbike">Motorbike</option>
                    </select>
                </div>

                <!-- Trạng thái -->
                <div class="mb-3">
                    <label class="form-label fw-bold">Trạng thái ban đầu</label>
                    <select name="status" class="form-select" required>
                        <option value="">-- Chọn trạng thái --</option>
                        <option value="Empty">Empty (Trống)</option>
                        <option value="Booked">Booked (Đã đặt)</option>
                        <option value="Occupied">Occupied (Đang dùng)</option>
                    </select>
                </div>

                <!-- BUTTON -->
                <button type="submit" class="btn btn-success w-100">
                    <i class="fas fa-save"></i> Thêm chỗ đỗ
                </button>

                <!-- QUAY LẠI -->
                <a href="dashboard" class="btn btn-secondary w-100 mt-2">
                    ← Quay lại Dashboard
                </a>

            </form>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />