<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container mt-5" style="max-width: 600px;">
    <div class="card shadow-sm border-0">
        <div class="card-header bg-danger text-white">
            <h4 class="mb-0">Quên mật khẩu</h4>
        </div>
        <div class="card-body">

            <c:if test="${error != null}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <c:if test="${success != null}">
                <div class="alert alert-success">${success}</div>
            </c:if>

            <form action="forgot-password" method="POST">
                <div class="mb-3">
                    <label class="form-label">Nhập email đã đăng ký</label>
                    <input type="email" name="email" class="form-control" required>
                </div>

                <button type="submit" class="btn btn-warning w-100">Tạo liên kết đặt lại mật khẩu</button>
            </form>

            <c:if test="${resetLink != null}">
                <div class="alert alert-info mt-3">
                    <strong>Link đặt lại mật khẩu:</strong><br>
                    <a href="${resetLink}">${resetLink}</a>
                </div>
            </c:if>

            <div class="mt-3 text-center">
                <a href="login">Quay lại đăng nhập</a>
            </div>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />