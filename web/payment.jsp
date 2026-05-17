<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<style>
    /* Active Link cho Sidebar */
    .sidebar-menu li:nth-child(10) { background: #34495e; border-radius: 5px; }
    .sidebar-menu li:nth-child(10) a { color: #fff; padding-left: 10px; }
</style>

<div class="container-fluid">
    <div class="row justify-content-center">
        <!-- Báo cáo Doanh Thu Ngắn Gọn -->
        <div class="col-md-8">
            <div class="card shadow-sm border-0 mb-4">
                <div class="card-header bg-dark text-white py-3 d-flex justify-content-between align-items-center">
                    <h5 class="m-0"><i class="fas fa-chart-bar"></i> Báo Cáo Doanh Thu Hệ Thống</h5>
                    <button class="btn btn-sm btn-outline-light"><i class="fas fa-print"></i> In Báo Cáo</button>
                </div>
                <div class="card-body text-center py-5">
                    <h6 class="text-uppercase text-muted mb-3">Tổng Doanh Thu Ghi Nhận Hôm Nay (VNĐ)</h6>
                    <h1 class="display-4 font-weight-bold text-success mb-4">
                        <fmt:formatNumber value="${todayRevenue}" type="number" groupingUsed="true"/> đ
                    </h1>
                    
              
                </div>
                <div class="card-footer bg-light text-muted text-center py-3">
                    <small><i class="fas fa-info-circle"></i> Báo cáo này được cập nhật theo thời gian thực mỗi khi có lượt xe thanh toán (Checkout) thành công.</small>
                </div>
            </div>
            
            <!-- Biểu đồ minh họa (Ghi nhận dữ liệu thực tế) -->
            <div class="card shadow-sm border-0">
                <div class="card-header bg-white py-3">
                    <h6 class="m-0 font-weight-bold text-primary"><i class="fas fa-chart-line"></i> Biểu đồ doanh thu 7 ngày gần nhất (Dữ liệu thực tế)</h6>
                </div>
                <div class="card-body">
                    <!-- Placeholder cho Chart.js -->
                    <canvas id="revenueChart" height="100"></canvas>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Chart.js Thư viện vẽ biểu đồ -->
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script>
    const ctx = document.getElementById('revenueChart');
    
    // Chuẩn bị dữ liệu từ Server (Java Map)
    const labels = [];
    const dataValues = [];
    
    <c:forEach items="${chartData}" var="entry">
        labels.push("${entry.key}"); 
        dataValues.push(${entry.value});
    </c:forEach>

    // Nếu không có dữ liệu 7 ngày qua, hiển thị thông báo rỗng hoặc mảng mặc định
    if(labels.length === 0) {
        labels.push("Hôm nay");
        dataValues.push(${todayRevenue});
    }

    new Chart(ctx, {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Doanh thu thực tế (VNĐ)',
                data: dataValues,
                borderWidth: 3,
                borderColor: '#1cc88a',
                backgroundColor: 'rgba(28, 200, 138, 0.1)',
                pointBackgroundColor: '#1cc88a',
                fill: true,
                tension: 0.3
            }]
        },
        options: {
            responsive: true,
            scales: {
                y: {
                    beginAtZero: true,
                    ticks: {
                        callback: function(value) {
                            return value.toLocaleString() + ' đ';
                        }
                    }
                }
            },
            plugins: {
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            return 'Doanh thu: ' + context.parsed.y.toLocaleString() + ' VNĐ';
                        }
                    }
                }
            }
        }
    });
</script>

<jsp:include page="includes/footer.jsp" />
