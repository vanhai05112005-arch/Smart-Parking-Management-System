<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<style>
    .sidebar-menu li:nth-child(4) {
        background: #34495e;
        border-radius: 5px;
    }
    .sidebar-menu li:nth-child(4) a {
        color: #fff;
        padding-left: 10px;
    }
</style>

<div class="container-fluid">
    <!-- Thông báo -->
    <c:if test="${param.error != null}">
        <div class="alert alert-danger">
            <c:choose>
                <c:when test="${param.error == 'empty_plate'}">Biển số xe không được để trống!</c:when>
                <c:when test="${param.error == 'invalid_plate_format'}">Biển số không đúng định dạng! Ví dụ: 29A-12345 hoặc 51H-999.99</c:when>
                <c:when test="${param.error == 'invalid_spot'}">Vị trí đỗ không hợp lệ!</c:when>
                <c:when test="${param.error == 'spot_not_empty'}">Vị trí này hiện không còn trống!</c:when>
                <c:when test="${param.error == 'plate_already_inside'}">Biển số này đang có xe trong bãi!</c:when>
                <c:when test="${param.error == 'checkin_failed'}">Check-in thất bại, vui lòng thử lại!</c:when>
                <c:when test="${param.error == 'checkout_failed'}">Trả xe thất bại!</c:when>
                <c:when test="${param.error == 'session_not_found'}">Không tìm thấy phiên gửi xe!</c:when>
                <c:when test="${param.error == 'invalid_number'}">Dữ liệu số không hợp lệ!</c:when>
                <c:when test="${param.error == 'system_error'}">Có lỗi hệ thống xảy ra!</c:when>
                <c:otherwise>Có lỗi xảy ra.</c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <c:if test="${param.success != null}">
        <div class="alert alert-success">
            <c:choose>
                <c:when test="${param.success == 'checkin_success'}">Check-in xe vào bãi thành công!</c:when>
                <c:when test="${param.success == 'checkout_success'}">Trả xe và thanh toán thành công!</c:when>
                <c:when test="${param.success == '1'}">Thao tác thành công!</c:when>
                <c:otherwise>Thao tác thành công!</c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <div class="row">
        <!-- Form Check-in -->
        <div class="col-md-4 mb-4">
            <div class="card shadow-sm border-0">
                <div class="card-header bg-primary text-white">
                    <h5><i class="fas fa-sign-in-alt"></i> Nhận Xe Vào</h5>
                </div>
                <div class="card-body">
                    <form action="check-in-out" method="POST" onsubmit="return confirmCheckIn(this);">
                        <input type="hidden" name="action" value="checkin">

                        <input type="text" name="licensePlate" id="licensePlate" class="form-control mb-3"
                               placeholder="VD: 29A-12345 hoặc 51H-999.99"
                               pattern="^[0-9]{2}[A-Z]{1,2}-[0-9]{4,5}(\.[0-9]{2})?$"
                               title="Biển số phải đúng định dạng, ví dụ: 29A-12345 hoặc 51H-999.99"
                               oninput="this.value = this.value.toUpperCase()"
                               required>

                        <select name="spotId" id="spotId" class="form-select mb-3" required>
                            <option value="">Chọn vị trí</option>
                            <c:forEach items="${zones}" var="z">
                                <c:if test="${not empty z.spots}">
                                    <optgroup label="${z.zoneName}">
                                        <c:forEach items="${z.spots}" var="s">
                                            <option value="${s.spotID}">${s.spotName}</option>
                                        </c:forEach>
                                    </optgroup>
                                </c:if>
                            </c:forEach>
                        </select>

                        <button class="btn btn-success w-100">Check-in</button>
                    </form>
                </div>
            </div>
        </div>

        <!-- Xe đang trong bãi -->
        <div class="col-md-8 mb-4">
            <div class="card shadow-sm border-0">
                <div class="card-header">
                    <h5>Xe đang trong bãi</h5>
                </div>
                <div class="card-body p-0">
                    <table class="table text-center">
                        <tr>
                            <th>Biển số</th>
                            <th>Vị trí</th>
                            <th>Giờ vào</th>
                            <th>Hành động</th>
                        </tr>
                        <c:forEach items="${parkedVehicles}" var="v">
                            <tr>
                                <td>${v.licensePlate}</td>
                                <td>${v.spotName}</td>
                                <td><fmt:formatDate value="${v.timeIn}" pattern="dd/MM HH:mm"/></td>
                                <td>
                                    <form method="POST" action="check-in-out"
                                          onsubmit="return confirmCheckOut('${v.licensePlate}', '${v.spotName}');">
                                        <input type="hidden" name="action" value="checkout">
                                        <input type="hidden" name="sessionId" value="${v.sessionID}">
                                        <button class="btn btn-danger btn-sm">Trả xe</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <!-- LỊCH SỬ XE ĐÃ RA KHỎI BÃI -->
    <div class="row">
        <div class="col-12">
            <div class="card shadow-sm border-0">
                <div class="card-header bg-white">
                    <h5><i class="fas fa-history"></i> Lịch sử gửi xe</h5>
                </div>
                <div class="card-body p-0">
                    <table class="table table-striped text-center">
                        <tr>
                            <th>Biển số</th>
                            <th>Vị trí</th>
                            <th>Giờ vào</th>
                            <th>Giờ ra</th>
                            <th>Phí</th>
                        </tr>
                        <c:choose>
                            <c:when test="${not empty sessionHistory}">
                                <c:forEach items="${sessionHistory}" var="h">
                                    <tr>
                                        <td>${h.licensePlate}</td>
                                        <td>${h.spotName}</td>
                                        <td><fmt:formatDate value="${h.timeIn}" pattern="dd/MM HH:mm"/></td>
                                        <td><fmt:formatDate value="${h.timeOut}" pattern="dd/MM HH:mm"/></td>
                                        <td class="text-danger fw-bold">
                                            <fmt:formatNumber value="${h.fee}" /> đ
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <tr>
                                    <td colspan="5">Chưa có dữ liệu</td>
                                </tr>
                            </c:otherwise>
                        </c:choose>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
    function confirmCheckIn(form) {
        const plate = form.licensePlate.value.trim();
        const spotSelect = form.spotId;
        const spotText = spotSelect.options[spotSelect.selectedIndex].text;

        return confirm(
                "Xác nhận check-in xe vào bãi?\n"
                + "Biển số: " + plate + "\n"
                + "Vị trí: " + spotText
                );
    }

    function confirmCheckOut(plate, spotName) {
        return confirm(
                "Xác nhận trả xe?\n"
                + "Biển số: " + plate + "\n"
                + "Vị trí: " + spotName
                );
    }
</script>

<jsp:include page="includes/footer.jsp" />