<jsp:include page="includes/header.jsp" />
<%@page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<style>
    /* Active Link cho Sidebar (Dùng JS hoặc style nội tuyến tạm) */
    .sidebar-menu li:nth-child(2) { background: #34495e; border-radius: 5px; }
    .sidebar-menu li:nth-child(2) a { color: #fff; padding-left: 10px; }

    /* Map UI */
    .parking-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
        gap: 15px;
        padding: 20px;
        background: #f8f9fa;
        border-radius: 8px;
        border: 2px dashed #dee2e6;
    }
    
    .spot {
        height: 120px;
        border-radius: 8px;
        display: flex;
        flex-direction: column;
        justify-content: center;
        align-items: center;
        color: white;
        font-weight: bold;
        box-shadow: 0 4px 6px rgba(0,0,0,0.1);
        transition: transform 0.2s;
        cursor: pointer;
    }
    
    .spot:hover {
        transform: scale(1.05);
    }
    
    .spot-Empty {
        background: #1cc88a; /* Xanh lá */
    }
    
    .spot-Occupied {
        background: #e74a3b; /* Đỏ */
    }
    
    .spot-Booked {
        background: #f6c23e; /* Vàng */
    }

    .spot-Available {
        background: #4e73df; /* Xanh dương */
    }

    .spot i {
        font-size: 2rem;
        margin-bottom: 5px;
    }
    
    .zone-title {
        border-left: 5px solid #4e73df;
        padding-left: 10px;
        margin-top: 30px;
        margin-bottom: 15px;
    }
</style>

<div class="container-fluid">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h3 class="text-dark m-0">Sơ Đồ Bãi Xe Trực Quan</h3>
        <div class="d-flex gap-3">
            <span class="badge bg-success p-2"><i class="fas fa-car-side"></i> Trống (Empty)</span>
            <span class="badge bg-primary p-2"><i class="fas fa-car-side"></i> Sẵn sàng (Available)</span>
            <span class="badge bg-danger p-2"><i class="fas fa-car-side"></i> Đang Đỗ (Occupied)</span>
            <span class="badge bg-warning text-dark p-2"><i class="fas fa-calendar-check"></i> Đã Đặt (Booked)</span>
        </div>
    </div>

    <!-- Vòng lặp các Khu vực (Zones) -->
    <c:forEach items="${zones}" var="z">
        <div class="card shadow-sm mb-4 border-0">
            <div class="card-body">
                <h4 class="zone-title text-primary">${z.zoneName} <small class="text-muted fs-6">(${z.description})</small></h4>
                
                <div class="parking-grid">
                    <c:forEach items="${z.spots}" var="spot">
                        <div class="spot spot-${spot.status}" title="Loại xe: ${spot.type}">
                            <!-- Icon dựa trên loại xe -->
                            <c:if test="${spot.type == 'Car'}"><i class="fas fa-car"></i></c:if>
                            <c:if test="${spot.type == 'Motorbike'}"><i class="fas fa-motorcycle"></i></c:if>
                            <span>${spot.spotName}</span>
                            <small style="font-size: 0.7rem; opacity: 0.8">${spot.status}</small>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>
    </c:forEach>
</div>

<jsp:include page="includes/footer.jsp" />
