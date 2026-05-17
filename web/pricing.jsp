<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container mt-4">
    <h3>Quản lý bảng giá</h3>

    <c:if test="${param.error != null}">
        <div class="alert alert-danger">
            <c:choose>
                <c:when test="${param.error == 'empty'}">Vui lòng nhập đầy đủ thông tin!</c:when>
                <c:when test="${param.error == 'invalid_price'}">Giá phải lớn hơn 0!</c:when>
                <c:when test="${param.error == 'invalid_id'}">ID không hợp lệ!</c:when>
                <c:otherwise>Đã xảy ra lỗi!</c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <c:if test="${param.success != null}">
        <div class="alert alert-success">
            <c:choose>
                <c:when test="${param.success == 'added'}">Thêm bảng giá thành công!</c:when>
                <c:when test="${param.success == 'updated'}">Cập nhật bảng giá thành công!</c:when>
                <c:when test="${param.success == 'deleted'}">Xóa bảng giá thành công!</c:when>
                <c:otherwise>Thao tác thành công!</c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <form action="manage-pricing" method="post" class="card p-3 mb-4">
        <input type="hidden" name="id" value="${editPricing.id}">

        <div class="mb-3">
            <label class="form-label">Loại xe</label>
            <input type="text" name="vehicleType" class="form-control"
                   value="${editPricing.vehicleType}"
                   placeholder="VD: Car, Motorbike, Truck, Bicycle..."
                   required>
            <!--            <select name="vehicleType" class="form-select" required>
                            <option value="">-- Chọn loại xe --</option>
                            <option value="Car" <c:if test="${editPricing.vehicleType == 'Car'}">selected</c:if>>Car</option>
                            <option value="Motorbike" <c:if test="${editPricing.vehicleType == 'Motorbike'}">selected</c:if>>Motorbike</option>
                        </select>-->

            </div>

            <div class="mb-3">
                <label class="form-label">Giá</label>
                <input type="number" step="0.01" name="price" class="form-control"
                       value="${editPricing.price}" required>
        </div>

        <div>
            <button type="submit" class="btn btn-primary">
                <c:choose>
                    <c:when test="${not empty editPricing}">Cập nhật</c:when>
                    <c:otherwise>Thêm mới</c:otherwise>
                </c:choose>
            </button>

            <a href="manage-pricing" class="btn btn-secondary">Làm mới</a>
        </div>
    </form>

    <table class="table table-bordered text-center">
        <thead class="table-light">
            <tr>
                <th>ID</th>
                <th>Loại xe</th>
                <th>Giá</th>
                <th>Hành động</th>
            </tr>
        </thead>
        <tbody>
            <c:choose>
                <c:when test="${not empty pricingList}">
                    <c:forEach items="${pricingList}" var="p">
                        <tr>
                            <td>${p.id}</td>
                            <td>${p.vehicleType}</td>
                            <td>${p.price}</td>
                            <td>
                                <a href="manage-pricing?action=edit&id=${p.id}"
                                   class="btn btn-warning btn-sm">
                                    Sửa
                                </a>
                                <a href="manage-pricing?action=delete&id=${p.id}"
                                   class="btn btn-danger btn-sm"
                                   onclick="return confirm('Bạn có chắc muốn xóa bảng giá này?');">
                                    Xóa
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <tr>
                        <td colspan="4" class="text-muted py-4">Chưa có dữ liệu bảng giá</td>
                    </tr>
                </c:otherwise>
            </c:choose>
        </tbody>
    </table>
</div>

<jsp:include page="includes/footer.jsp" />