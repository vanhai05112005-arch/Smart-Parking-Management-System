<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="container mt-4" style="max-width: 700px;">
    <div class="card shadow-sm border-0">
        <div class="card-header bg-info text-white">
            <h4 class="mb-0">Cập nhật thông tin cá nhân</h4>
        </div>
        <div class="card-body">

            <c:if test="${error != null}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <c:if test="${success != null}">
                <div class="alert alert-success">${success}</div>
            </c:if>

            <form action="profile" method="POST">
                <div class="mb-3">
                    <label class="form-label">Tên đăng nhập</label>
                    <input type="text" class="form-control" value="${userProfile.username}" readonly>
                </div>

                <div class="mb-3">
                    <label class="form-label">Họ và tên</label>
                    <input type="text" name="fullName" class="form-control" value="${userProfile.fullName}" required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Số điện thoại</label>
                    <input type="text" name="phone" class="form-control"
                           value="${userProfile.phone}"
                           maxlength="10"
                           pattern="0[0-9]{9}"
                           title="Số điện thoại phải đúng 10 chữ số và bắt đầu bằng số 0"
                           required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Email</label>
                    <input type="email" name="email" class="form-control" value="${userProfile.email}" required>
                </div>

                <button type="submit" class="btn btn-primary w-100">Lưu thay đổi</button>
            </form>
        </div>
    </div>
</div>

<jsp:include page="includes/footer.jsp" />