<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container mt-4">
    <h3>Sửa vị trí đỗ</h3>

    <c:if test="${param.error == 'empty'}">
        <div class="alert alert-danger">
            Vui lòng nhập đầy đủ thông tin!
        </div>
    </c:if>

    <c:if test="${param.error == 'update_failed'}">
        <div class="alert alert-danger">
            Cập nhật vị trí đỗ thất bại!
        </div>
    </c:if>

    <c:if test="${param.error == 'spot_has_active_vehicle'}">
        <div class="alert alert-danger">
            Không thể chuyển trạng thái về Empty vì vị trí này đang có xe gửi trong bãi!
        </div>
    </c:if>

    <form action="manage-spot" method="post" class="card p-3">
        <input type="hidden" name="spotId" value="${editSpot.spotID}">

        <div class="mb-3">
            <label class="form-label">Tên vị trí</label>
            <input type="text" name="spotName" class="form-control" value="${editSpot.spotName}" required>
        </div>

        <div class="mb-3">
            <label class="form-label">Khu vực</label>
            <select name="zoneId" class="form-select" required>
                <c:forEach items="${zones}" var="z">
                    <option value="${z.zoneID}" <c:if test="${z.zoneID == editSpot.zoneID}">selected</c:if>>
                        ${z.zoneName}
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="mb-3">
            <label class="form-label">Loại xe</label>
            <select name="type" class="form-select" required>
                <option value="Car" <c:if test="${editSpot.type == 'Car'}">selected</c:if>>Car</option>
                <option value="Motorbike" <c:if test="${editSpot.type == 'Motorbike'}">selected</c:if>>Motorbike</option>
            </select>
        </div>

        <div class="mb-3">
            <label class="form-label">Trạng thái</label>
            <select name="status" class="form-select" required>
                <option value="Empty" <c:if test="${editSpot.status == 'Empty'}">selected</c:if>>Empty</option>
                <option value="Occupied" <c:if test="${editSpot.status == 'Occupied'}">selected</c:if>>Occupied</option>
                <option value="Booked" <c:if test="${editSpot.status == 'Booked'}">selected</c:if>>Booked</option>
            </select>
        </div>

        <div>
            <button type="submit" class="btn btn-primary">Lưu thay đổi</button>
            <a href="spots" class="btn btn-secondary">Quay lại</a>
        </div>
    </form>
</div>

<jsp:include page="includes/footer.jsp" />