<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container mt-4">
    <div class="row">

        <!-- Form thêm / sửa khu vực -->
        <div class="col-md-4 mb-4">
            <div class="card shadow-sm border-0">
                <div class="card-header bg-primary text-white">
                    <h5 class="mb-0">
                        <c:choose>
                            <c:when test="${editZone != null}">
                                Cập nhật khu vực
                            </c:when>
                            <c:otherwise>
                                Thêm khu vực mới
                            </c:otherwise>
                        </c:choose>
                    </h5>
                </div>

                <div class="card-body">
                    <c:if test="${param.error == 'empty'}">
                        <div class="alert alert-danger">Vui lòng nhập đầy đủ thông tin!</div>
                    </c:if>

                    <c:if test="${param.error == 'duplicate_name'}">
                        <div class="alert alert-danger">Tên khu vực đã tồn tại!</div>
                    </c:if>

                    <c:if test="${param.error == 'invalid_capacity'}">
                        <div class="alert alert-danger">Sức chứa phải lớn hơn 0!</div>
                    </c:if>

                    <form action="manage-zones" method="POST">
                        <input type="hidden" name="zoneId" value="${editZone.zoneID}" />

                        <div class="mb-3">
                            <label class="form-label">Tên khu vực</label>
                            <input type="text" name="zoneName" class="form-control"
                                   value="${editZone.zoneName}" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Mô tả</label>
                            <input type="text" name="description" class="form-control"
                                   value="${editZone.description}" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Sức chứa</label>
                            <input type="number" name="capacity" class="form-control"
                                   value="${editZone.capacity}" min="1" required>
                        </div>

                        <button type="submit" class="btn btn-primary w-100">
                            <c:choose>
                                <c:when test="${editZone != null}">
                                    Cập nhật
                                </c:when>
                                <c:otherwise>
                                    Thêm mới
                                </c:otherwise>
                            </c:choose>
                        </button>

                        <c:if test="${editZone != null}">
                            <a href="manage-zones" class="btn btn-secondary w-100 mt-2">Hủy sửa</a>
                        </c:if>
                    </form>
                </div>
            </div>
        </div>

        <!-- Danh sách khu vực -->
        <div class="col-md-8 mb-4">
            <div class="card shadow-sm border-0">
                <div class="card-header bg-dark text-white">
                    <h5 class="mb-0">Danh sách khu vực</h5>
                </div>

                <div class="card-body">
                    <c:if test="${param.success == 'added'}">
                        <div class="alert alert-success">Thêm khu vực thành công!</div>
                    </c:if>

                    <c:if test="${param.success == 'updated'}">
                        <div class="alert alert-success">Cập nhật khu vực thành công!</div>
                    </c:if>

                    <c:if test="${param.success == 'deleted'}">
                        <div class="alert alert-success">Xóa khu vực thành công!</div>
                    </c:if>

                    <c:if test="${param.error == 'zone_has_spots'}">
                        <div class="alert alert-danger">
                            Không thể xóa khu vực vì vẫn còn chỗ đỗ trong khu vực này!
                        </div>
                    </c:if>

                    <c:if test="${param.error == 'delete_failed'}">
                        <div class="alert alert-danger">Xóa khu vực thất bại!</div>
                    </c:if>

                    <c:if test="${param.error == 'add_failed'}">
                        <div class="alert alert-danger">Thêm khu vực thất bại!</div>
                    </c:if>

                    <c:if test="${param.error == 'update_failed'}">
                        <div class="alert alert-danger">Cập nhật khu vực thất bại!</div>
                    </c:if>

                    <c:if test="${param.error == 'invalid_id'}">
                        <div class="alert alert-danger">ID khu vực không hợp lệ!</div>
                    </c:if>

                    <div class="table-responsive">
                        <table class="table table-bordered table-hover text-center align-middle">
                            <thead class="table-light">
                                <tr>
                                    <th>ID</th>
                                    <th>Tên khu vực</th>
                                    <th>Mô tả</th>
                                    <th>Sức chứa</th>
                                    <th>Hành động</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${zones}" var="z">
                                    <tr>
                                        <td>${z.zoneID}</td>
                                        <td>${z.zoneName}</td>
                                        <td>${z.description}</td>
                                        <td>${z.capacity}</td>
                                        <td>
                                            <a href="manage-zones?action=edit&id=${z.zoneID}"
                                               class="btn btn-sm btn-warning">
                                                Sửa
                                            </a>

                                            <a href="manage-zones?action=delete&id=${z.zoneID}"
                                               class="btn btn-sm btn-danger"
                                               onclick="return confirm('Bạn có chắc muốn xóa khu vực này không?')">
                                                Xóa
                                            </a>
                                        </td>
                                    </tr>
                                </c:forEach>

                                <c:if test="${empty zones}">
                                    <tr>
                                        <td colspan="5">Không có dữ liệu khu vực</td>
                                    </tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>

    </div>
</div>

<jsp:include page="includes/footer.jsp" />