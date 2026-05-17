package controller;

import dal.ParkingDAO;
import dal.SessionDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.ParkingSpot;
import model.ParkingZone;
import model.User;

public class ManageSpotController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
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

        ParkingDAO dao = new ParkingDAO();
        String action = request.getParameter("action");
        String idRaw = request.getParameter("id");

        if (action != null && idRaw != null && !idRaw.trim().isEmpty()) {
            try {
                int spotId = Integer.parseInt(idRaw);

                if ("edit".equals(action)) {
                    ParkingSpot spot = dao.getSpotDetail(spotId);
                    List<ParkingZone> zones = dao.getAllZones();

                    request.setAttribute("editSpot", spot);
                    request.setAttribute("zones", zones);
                    request.getRequestDispatcher("manage_spot.jsp").forward(request, response);
                    return;
                }

                if ("delete".equals(action)) {
                    if (!dao.canDeleteSpot(spotId)) {
                        response.sendRedirect("spots?error=cannot_delete");
                        return;
                    }

                    boolean deleted = dao.deleteParkingSpot(spotId);
                    if (deleted) {
                        response.sendRedirect("spots?success=deleted");
                    } else {
                        response.sendRedirect("spots?error=delete_failed");
                    }
                    return;
                }

            } catch (NumberFormatException e) {
                response.sendRedirect("spots?error=invalid_id");
                return;
            }
        }

        response.sendRedirect("spots");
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

        ParkingDAO dao = new ParkingDAO();
        SessionDAO sDao = new SessionDAO();

        try {
            int spotId = Integer.parseInt(request.getParameter("spotId"));
            int zoneId = Integer.parseInt(request.getParameter("zoneId"));
            String spotName = request.getParameter("spotName");
            String type = request.getParameter("type");
            String status = request.getParameter("status");

            if (spotName == null || spotName.trim().isEmpty()
                    || type == null || type.trim().isEmpty()
                    || status == null || status.trim().isEmpty()) {
                response.sendRedirect("manage-spot?action=edit&id=" + spotId + "&error=empty");
                return;
            }

            // Chặn đổi về Empty nếu spot đang có xe trong bãi
            if (sDao.hasActiveSessionBySpotId(spotId) && "Empty".equalsIgnoreCase(status.trim())) {
                response.sendRedirect("manage-spot?action=edit&id=" + spotId + "&error=spot_has_active_vehicle");
                return;
            }

            boolean updated = dao.updateParkingSpot(
                    spotId,
                    zoneId,
                    spotName.trim().toUpperCase(),
                    type.trim(),
                    status.trim()
            );

            if (updated) {
                response.sendRedirect("spots?success=updated");
            } else {
                response.sendRedirect("manage-spot?action=edit&id=" + spotId + "&error=update_failed");
            }

        } catch (Exception e) {
            response.sendRedirect("spots?error=system_error");
        }
    }
}