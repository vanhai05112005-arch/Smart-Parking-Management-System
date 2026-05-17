<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container mt-4">
    <div class="card shadow-sm border-0">
        <div class="card-header bg-dark text-white">
            <h4 class="mb-0">Quản lý tài khoản</h4>
        </div>
        <div class="card-body">

            <c:if test="${param.error == 'self_lock'}">
                <div class="alert alert-danger">Bạn không thể tự khóa chính tài khoản của mình!</div>
            </c:if>

            <c:if test="${param.error == 'invalid_id'}">
                <div class="alert alert-danger">ID tài khoản không hợp lệ!</div>
            </c:if>

            <div class="table-responsive">
                <table class="table table-bordered table-hover text-center align-middle">
                    <thead class="table-light">
                        <tr>
                            <th>ID</th>
                            <th>Tài khoản</th>
                            <th>Họ tên</th>
                            <th>SĐT</th>
                            <th>Email</th>
                            <th>Role</th>
                            <th>Trạng thái</th>
                            <th>Hành động</th>
                        </tr>
                    </thead>

                    <tbody>
                        <c:forEach items="${users}" var="u">
                            <tr>
                                <td>${u.userID}</td>
                                <td>${u.username}</td>
                                <td>${u.fullName}</td>
                                <td>${u.phone}</td>
                                <td>${u.email}</td>
                                <td>${u.role.roleName}</td>

                                <td>
                                    <c:choose>
                                        <c:when test="${u.active}">
                                            <span class="badge bg-success">Đang hoạt động</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-danger">Đã khóa</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <td>
                                    <c:choose>
                                        <c:when test="${u.active}">
                                            <a href="manage-users?action=lock&id=${u.userID}"
                                               class="btn btn-sm btn-danger"
                                               onclick="return confirm('Bạn có chắc muốn khóa tài khoản này không?')">
                                                Khóa
                                            </a>
                                        </c:when>
                                        <c:otherwise>
                                            <a href="manage-users?action=unlock&id=${u.userID}"
                                               class="btn btn-sm btn-success"
                                               onclick="return confirm('Bạn có chắc muốn mở tài khoản này không?')">
                                                Mở
                                            </a>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>

                        <c:if test="${empty users}">
                            <tr>
                                <td colspan="8">Không có dữ liệu người dùng</td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>

        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />