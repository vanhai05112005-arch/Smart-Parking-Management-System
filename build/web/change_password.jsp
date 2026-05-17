<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container mt-5" style="max-width: 600px;">
    <div class="card shadow-sm border-0">
        <div class="card-header bg-warning">
            <h4 class="mb-0">Đổi mật khẩu</h4>
        </div>
        <div class="card-body">

            <c:if test="${error != null}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <c:if test="${success != null}">
                <div class="alert alert-success">${success}</div>
            </c:if>

            <form action="change-password" method="POST">
                <div class="mb-3">
                    <label class="form-label">Mật khẩu cũ</label>
                    <input type="password" name="oldPassword" class="form-control" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Mật khẩu mới</label>
                    <input type="password" name="newPassword" class="form-control" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Xác nhận mật khẩu mới</label>
                    <input type="password" name="confirmPassword" class="form-control" required>
                </div>

                <button type="submit" class="btn btn-primary w-100">Đổi mật khẩu</button>
            </form>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />