<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container mt-4">
    <h3>Tìm kiếm chỗ đỗ</h3>

    <c:if test="${param.success == 'updated'}">
        <div class="alert alert-success">
            Cập nhật vị trí đỗ thành công!
        </div>
    </c:if>

    <c:if test="${param.success == 'deleted'}">
        <div class="alert alert-success">
            Xóa vị trí đỗ thành công!
        </div>
    </c:if>

    <c:if test="${param.error != null}">
        <div class="alert alert-danger">
            <c:choose>
                <c:when test="${param.error == 'cannot_delete'}">
                    Không thể xóa vị trí đỗ này vì đã có dữ liệu booking hoặc lịch sử gửi xe liên quan!
                </c:when>
                <c:when test="${param.error == 'delete_failed'}">
                    Xóa vị trí đỗ thất bại!
                </c:when>
                <c:when test="${param.error == 'invalid_id'}">
                    ID vị trí đỗ không hợp lệ!
                </c:when>
                <c:when test="${param.error == 'system_error'}">
                    Có lỗi hệ thống xảy ra!
                </c:when>
                <c:otherwise>
                    Có lỗi xảy ra!
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>


    <form method="GET" action="spots" class="row mb-3">
        <div class="col-md-2">
            <input type="text" name="keyword" class="form-control"
                   placeholder="Tên (A1, B2...)"
                   value="${keyword}">
        </div>

        <div class="col-md-2">
            <select name="type" class="form-select">
                <option value="">Loại xe</option>
                <option value="Car" <c:if test="${type == 'Car'}">selected</c:if>>Car</option>
                <option value="Motorbike" <c:if test="${type == 'Motorbike'}">selected</c:if>>Motorbike</option>
                </select>
            </div>

            <div class="col-md-2">
                <select name="status" class="form-select">
                    <option value="">Trạng thái</option>
                    <option value="Empty" <c:if test="${status == 'Empty'}">selected</c:if>>Empty</option>
                <option value="Occupied" <c:if test="${status == 'Occupied'}">selected</c:if>>Occupied</option>
                <option value="Booked" <c:if test="${status == 'Booked'}">selected</c:if>>Booked</option>
                </select>
            </div>

            <div class="col-md-2">
                <select name="zoneId" class="form-select">
                    <option value="">Khu vực</option>
                    <option value="1" <c:if test="${zoneId == 1}">selected</c:if>>Zone 1</option>
                <option value="2" <c:if test="${zoneId == 2}">selected</c:if>>Zone 2</option>
                </select>
            </div>

            <div class="col-md-2">
                <select name="sortBy" class="form-select">
                    <option value="">Sắp xếp</option>
                    <option value="name" <c:if test="${sortBy == 'name'}">selected</c:if>>Tên</option>
                <option value="status" <c:if test="${sortBy == 'status'}">selected</c:if>>Trạng thái</option>
                <option value="empty_first" <c:if test="${sortBy == 'empty_first'}">selected</c:if>>Ưu tiên chỗ trống</option>
                </select>
            </div>

            <div class="col-md-2">
                <button class="btn btn-primary w-100">Tìm</button>
            </div>
        </form>

        <table class="table table-bordered text-center">
            <thead class="table-light">
                <tr>
                    <th>Tên</th>
                    <th>Zone</th>
                    <th>Loại</th>
                    <th>Trạng thái</th>
                    <th>Chi tiết</th>
                </tr>
            </thead>
            <tbody>
            <c:choose>
                <c:when test="${not empty spots}">
                    <c:forEach items="${spots}" var="s">
                        <tr>
                            <td>${s.spotName}</td>
                            <td>Zone ${s.zoneID}</td>
                            <td>${s.type}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${s.status == 'Empty'}">
                                        <span class="badge bg-success">Empty</span>
                                    </c:when>
                                    <c:when test="${s.status == 'Occupied'}">
                                        <span class="badge bg-danger">Occupied</span>
                                    </c:when>
                                    <c:when test="${s.status == 'Booked'}">
                                        <span class="badge bg-warning text-dark">Booked</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-secondary">${s.status}</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <a href="spot-detail?id=${s.spotID}" class="btn btn-info btn-sm">Xem</a>

                                <c:if test="${sessionScope.account.role.roleID == 1}">
                                    <a href="manage-spot?action=edit&id=${s.spotID}" class="btn btn-warning btn-sm">Sửa</a>

                                    <a href="manage-spot?action=delete&id=${s.spotID}"
                                       class="btn btn-danger btn-sm"
                                       onclick="return confirm('Bạn có chắc muốn xóa vị trí đỗ này?');">
                                        Xóa
                                    </a>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </c:when>

                <c:otherwise>
                    <tr>
                        <td colspan="5" class="text-muted py-4">Không tìm thấy chỗ đỗ phù hợp</td>
                    </tr>
                </c:otherwise>
            </c:choose>
        </tbody>
    </table>

    <!-- Paging -->
    <div class="d-flex justify-content-between align-items-center mt-3">
        <div>
            Tổng số bản ghi: <b>${totalRecords}</b>
        </div>

        <nav>
            <ul class="pagination mb-0">

                <!-- Previous -->
                <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                    <a class="page-link"
                       href="spots?keyword=${keyword}&type=${type}&status=${status}&zoneId=${zoneId}&sortBy=${sortBy}&page=${currentPage - 1}">
                        Previous
                    </a>
                </li>

                <!-- Page numbers -->
                <c:forEach begin="1" end="${totalPages}" var="i">
                    <li class="page-item ${currentPage == i ? 'active' : ''}">
                        <a class="page-link"
                           href="spots?keyword=${keyword}&type=${type}&status=${status}&zoneId=${zoneId}&sortBy=${sortBy}&page=${i}">
                            ${i}
                        </a>
                    </li>
                </c:forEach>

                <!-- Next -->
                <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                    <a class="page-link"
                       href="spots?keyword=${keyword}&type=${type}&status=${status}&zoneId=${zoneId}&sortBy=${sortBy}&page=${currentPage + 1}">
                        Next
                    </a>
                </li>
            </ul>
        </nav>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />