package controller;

import dal.ParkingDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.ParkingZone;
import model.User;

public class AddSpotController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");

        if (account == null) {
            response.sendRedirect("login");
            return;
        }

        // Chỉ Admin được thêm chỗ đỗ
        if (account.getRole().getRoleID() != 1) {
            response.sendRedirect("dashboard");
            return;
        }

        ParkingDAO pDao = new ParkingDAO();
        List<ParkingZone> zones = pDao.getAllZones();
        request.setAttribute("zones", zones);

        request.getRequestDispatcher("add_spot.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");

        if (account == null) {
            response.sendRedirect("login");
            return;
        }

        if (account.getRole().getRoleID() != 1) {
            response.sendRedirect("dashboard");
            return;
        }

        ParkingDAO pDao = new ParkingDAO();

        try {
            String zoneIdRaw = request.getParameter("zoneId");
            String spotName = request.getParameter("spotName");
            String type = request.getParameter("type");
            String status = request.getParameter("status");

            if (zoneIdRaw == null || zoneIdRaw.trim().isEmpty()
                    || spotName == null || spotName.trim().isEmpty()
                    || type == null || type.trim().isEmpty()
                    || status == null || status.trim().isEmpty()) {

                request.setAttribute("error", "Vui lòng nhập đầy đủ thông tin!");
                request.setAttribute("zones", pDao.getAllZones());
                request.getRequestDispatcher("add_spot.jsp").forward(request, response);
                return;
            }

            int zoneId = Integer.parseInt(zoneIdRaw);
            spotName = spotName.trim().toUpperCase();

            if (pDao.existsSpotName(spotName)) {
                request.setAttribute("error", "Tên vị trí đỗ đã tồn tại!");
                request.setAttribute("zones", pDao.getAllZones());
                request.getRequestDispatcher("add_spot.jsp").forward(request, response);
                return;
            }

            boolean success = pDao.addParkingSpot(zoneId, spotName, type, status);

            if (success) {
                response.sendRedirect("dashboard?success=spot_added");
                return;
            } else {
                request.setAttribute("error", "Thêm chỗ đỗ thất bại!");
                request.setAttribute("zones", pDao.getAllZones());
                request.getRequestDispatcher("add_spot.jsp").forward(request, response);
            }

        } catch (NumberFormatException e) {
            request.setAttribute("error", "Khu vực không hợp lệ!");
            request.setAttribute("zones", pDao.getAllZones());
            request.getRequestDispatcher("add_spot.jsp").forward(request, response);
        }
    }
}