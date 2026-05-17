<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container mt-5" style="max-width: 600px;">
    <div class="card shadow-sm border-0">
        <div class="card-header bg-primary text-white">
            <h4 class="mb-0">Đăng ký tài khoản</h4>
        </div>
        <div class="card-body">

            <c:if test="${error != null}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <form action="register" method="POST">
                <div class="mb-3">
                    <label class="form-label">Tên đăng nhập</label>
                    <input type="text" name="username" class="form-control" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Họ và tên</label>
                    <input type="text" name="fullName" class="form-control" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Số điện thoại</label>
                    <input type="text" name="phone" class="form-control"
                           maxlength="10"
                           pattern="0[0-9]{9}"
                           title="Số điện thoại phải đúng 10 chữ số và bắt đầu bằng số 0"
                           required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Email</label>
                    <input type="email" name="email" class="form-control" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Mật khẩu</label>
                    <input type="password" name="password" class="form-control" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Xác nhận mật khẩu</label>
                    <input type="password" name="confirmPassword" class="form-control" required>
                </div>

                <button type="submit" class="btn btn-success w-100">Đăng ký</button>
            </form>

            <div class="mt-3 text-center">
                <a href="login">Đã có tài khoản? Đăng nhập</a>
            </div>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />