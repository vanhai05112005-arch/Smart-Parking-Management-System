<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<style>
    .sidebar-menu li:nth-child(5) {
        background: #34495e;
        border-radius: 5px;
    }
    .sidebar-menu li:nth-child(5) a {
        color: #fff;
        padding-left: 10px;
    }
</style>

<div class="container-fluid">
    <div class="row">
        <div class="col-md-5 mb-4">
            <div class="card shadow-sm border-0">
                <div class="card-header bg-warning text-dark py-3">
                    <h5 class="m-0 font-weight-bold">
                        <i class="fas fa-calendar-alt"></i> Form Đặt Chỗ Trước
                    </h5>
                </div>
                <div class="card-body">
                    <c:if test="${param.error != null}">
                        <div class="alert alert-danger">
                            <c:choose>
                                <c:when test="${param.error == 'empty_plate'}">Biển số không được để trống!</c:when>
                                <c:when test="${param.error == 'start_in_past'}">Thời gian bắt đầu không hợp lệ!</c:when>
                                <c:when test="${param.error == 'invalid_time'}">Thời gian kết thúc phải sau thời gian bắt đầu!</c:when>
                                <c:when test="${param.error == 'spot_not_available'}">Vị trí đã có người đặt hoặc không khả dụng!</c:when>
                                <c:when test="${param.error == 'invalid_spot'}">Vị trí không hợp lệ!</c:when>
                                <c:when test="${param.error == 'overlap_time'}">Khung giờ này đã có người đặt chỗ trước rồi!</c:when>
                                <c:when test="${param.error == 'forbidden'}">Bạn không có quyền thao tác với booking này!</c:when>
                                <c:otherwise>Đã xảy ra lỗi!</c:otherwise>
                            </c:choose>
                        </div>
                    </c:if>

                    <c:if test="${param.success == 'created'}">
                        <div class="alert alert-success">
                            Đặt chỗ thành công! Vui lòng chờ duyệt.
                        </div>
                    </c:if>

                    <form action="booking" method="POST">
                        <div class="mb-3">
                            <label class="form-label font-weight-bold">Biển số xe</label>
                            <input type="text" name="licensePlate"
                                   class="form-control text-uppercase"
                                   placeholder="VD: 51H-999.99" required>
                        </div>

                        <div class="row mb-3">
                            <div class="col-6">
                                <label class="form-label font-weight-bold">Bắt đầu</label>
                                <input type="datetime-local" name="startTime" class="form-control" required>
                            </div>
                            <div class="col-6">
                                <label class="form-label font-weight-bold">Kết thúc</label>
                                <input type="datetime-local" name="endTime" class="form-control" required>
                            </div>
                        </div>

                        <div class="mb-4">
                            <label class="form-label font-weight-bold">Chọn vị trí đỗ</label>
                            <select name="spotId" class="form-select" required>
                                <option value="">-- Chọn vị trí --</option>
                                <c:forEach items="${zones}" var="z">
                                    <optgroup label="${z.zoneName} (${z.description})">
                                        <c:forEach items="${z.spots}" var="s">
                                            <c:if test="${s.status == 'Empty'}">
                                                <option value="${s.spotID}">
                                                    ${s.spotName}
                                                </option>
                                            </c:if>
                                        </c:forEach>
                                    </optgroup>
                                </c:forEach>
                            </select>
                        </div>

                        <button type="submit"
                                class="btn btn-warning w-100 font-weight-bold text-dark">
                            <i class="fas fa-check-circle"></i> Đặt Ngay
                        </button>
                    </form>
                </div>
            </div>
        </div>

        <div class="col-md-7 mb-4">
            <div class="card shadow-sm border-0 h-100">
                <div class="card-header bg-white py-3 border-bottom d-flex justify-content-between align-items-center">
                    <h5 class="m-0 text-dark">
                        <c:if test="${sessionScope.account.role.roleID == 1 || sessionScope.account.role.roleID == 2}">
                            <i class="fas fa-tasks text-primary"></i> Danh Sách Duyệt
                        </c:if>
                        <c:if test="${sessionScope.account.role.roleID == 3}">
                            <i class="fas fa-history text-primary"></i> Lịch Sử Của Bạn
                        </c:if>
                    </h5>
                </div>

                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover table-striped mb-0 text-center align-middle">
                            <thead class="table-light">
                                <tr>
                                    <th>#</th>
                                    <th>Biển số</th>
                                    <th>Vị trí</th>
                                    <th>Thời gian</th>
                                    <th>Trạng thái</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${not empty myBookings}">
                                        <c:forEach items="${myBookings}" var="b">
                                            <tr>
                                                <td>#BK${b.bookingID}</td>
                                                <td class="text-primary">
                                                    ${b.licensePlate}
                                                    <c:if test="${sessionScope.account.role.roleID == 1 || sessionScope.account.role.roleID == 2}">
                                                        (${b.customerName})
                                                    </c:if>
                                                </td>
                                                <td>${b.spotName}</td>
                                                <td>
                                                    <fmt:formatDate value="${b.startTime}" pattern="dd/MM HH:mm"/>
                                                    →
                                                    <fmt:formatDate value="${b.endTime}" pattern="dd/MM HH:mm"/>
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${b.status == 'Pending'}">
                                                            <span class="badge bg-warning text-dark">Chờ duyệt</span>

                                                            <c:if test="${sessionScope.account.role.roleID == 1 || sessionScope.account.role.roleID == 2}">
                                                                <br>
                                                                <a href="booking?action=confirm&id=${b.bookingID}"
                                                                   class="btn btn-sm btn-primary mt-1">
                                                                    Duyệt
                                                                </a>
                                                                <a href="booking?action=reject&id=${b.bookingID}"
                                                                   class="btn btn-sm btn-danger mt-1">
                                                                    Từ chối
                                                                </a>
                                                            </c:if>

                                                            <c:if test="${sessionScope.account.role.roleID == 3}">
                                                                <br>
                                                                <a href="booking?action=cancel&id=${b.bookingID}"
                                                                   class="btn btn-sm btn-warning mt-1"
                                                                   onclick="return confirm('Bạn có chắc muốn hủy đặt chỗ này không?')">
                                                                    Hủy
                                                                </a>
                                                            </c:if>
                                                        </c:when>

                                                        <c:when test="${b.status == 'Confirmed'}">
                                                            <span class="badge bg-success">Đã duyệt</span>

                                                            <c:if test="${sessionScope.account.role.roleID == 3}">
                                                                <br>
                                                                <a href="booking?action=cancel&id=${b.bookingID}"
                                                                   class="btn btn-sm btn-warning mt-1"
                                                                   onclick="return confirm('Bạn có chắc muốn hủy đặt chỗ này không?')">
                                                                    Hủy
                                                                </a>
                                                            </c:if>
                                                        </c:when>

                                                        <c:when test="${b.status == 'Rejected'}">
                                                            <span class="badge bg-danger">Từ chối</span>
                                                            <c:if test="${sessionScope.account.role.roleID == 1}">
                                                                <br>
                                                                <a href="booking?action=delete&id=${b.bookingID}"
                                                                   class="btn btn-sm btn-secondary mt-1"
                                                                   onclick="return confirm('Bạn có muốn xoá yêu cầu bị từ chối này không?')">
                                                                    Xoá
                                                                </a>
                                                            </c:if>
                                                        </c:when>

                                                        <c:when test="${b.status == 'Expired'}">
                                                            <span class="badge bg-dark">Không đến / Quá giờ</span>
                                                            <c:if test="${sessionScope.account.role.roleID == 1}">
                                                                <br>
                                                                <a href="booking?action=delete&id=${b.bookingID}"
                                                                   class="btn btn-sm btn-secondary mt-1"
                                                                   onclick="return confirm('Bạn có muốn xoá booking quá giờ này không?')">
                                                                    Xoá
                                                                </a>
                                                            </c:if>
                                                        </c:when>

                                                        <c:when test="${b.status == 'Cancelled'}">
                                                            <span class="badge bg-secondary">Đã hủy</span>
                                                        </c:when>

                                                        <c:otherwise>
                                                            <span class="badge bg-info">${b.status}</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:when>

                                    <c:otherwise>
                                        <tr>
                                            <td colspan="5" class="text-muted py-4">
                                                Không có dữ liệu
                                            </td>
                                        </tr>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />