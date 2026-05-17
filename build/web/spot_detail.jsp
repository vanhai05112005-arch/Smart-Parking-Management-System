<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>

<div class="container mt-4">
    <h3>Chi tiết chỗ đỗ</h3>

    <div class="card p-3">
        <p><b>Tên:</b> ${spot.spotName}</p>
        <p><b>Khu vực:</b> Zone ${spot.zoneID}</p>
        <p><b>Loại xe:</b> ${spot.type}</p>
        <p><b>Trạng thái:</b> ${spot.status}</p>
    </div>

    <a href="spots" class="btn btn-secondary mt-3">Quay lại</a>
</div>

<jsp:include page="includes/footer.jsp" />