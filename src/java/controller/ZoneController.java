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

public class ZoneController extends HttpServlet {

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

        ParkingDAO pDao = new ParkingDAO();
        String action = request.getParameter("action");
        String idRaw = request.getParameter("id");

        if (action != null && idRaw != null && !idRaw.trim().isEmpty()) {
            try {
                int zoneId = Integer.parseInt(idRaw);

                if ("edit".equals(action)) {
                    ParkingZone zone = pDao.getZoneById(zoneId);
                    request.setAttribute("editZone", zone);
                } else if ("delete".equals(action)) {
                    if (pDao.hasSpotsInZone(zoneId)) {
                        response.sendRedirect("manage-zones?error=zone_has_spots");
                        return;
                    }

                    boolean deleted = pDao.deleteZone(zoneId);
                    if (deleted) {
                        response.sendRedirect("manage-zones?success=deleted");
                    } else {
                        response.sendRedirect("manage-zones?error=delete_failed");
                    }
                    return;
                }

            } catch (NumberFormatException e) {
                response.sendRedirect("manage-zones?error=invalid_id");
                return;
            }
        }

        List<ParkingZone> zones = pDao.getAllZones();
        request.setAttribute("zones", zones);
        request.getRequestDispatcher("manage_zones.jsp").forward(request, response);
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

        String zoneIdRaw = request.getParameter("zoneId");
        String zoneName = request.getParameter("zoneName");
        String description = request.getParameter("description");
        String capacityRaw = request.getParameter("capacity");

        if (zoneName == null || zoneName.trim().isEmpty()
                || description == null || description.trim().isEmpty()
                || capacityRaw == null || capacityRaw.trim().isEmpty()) {
            response.sendRedirect("manage-zones?error=empty");
            return;
        }

        zoneName = zoneName.trim();
        description = description.trim();

        try {
            int capacity = Integer.parseInt(capacityRaw);

            if (capacity <= 0) {
                response.sendRedirect("manage-zones?error=invalid_capacity");
                return;
            }

            if (zoneIdRaw == null || zoneIdRaw.trim().isEmpty()) {
                if (pDao.existsZoneName(zoneName)) {
                    response.sendRedirect("manage-zones?error=duplicate_name");
                    return;
                }

                boolean added = pDao.addZone(zoneName, description, capacity);
                if (added) {
                    response.sendRedirect("manage-zones?success=added");
                } else {
                    response.sendRedirect("manage-zones?error=add_failed");
                }
                return;
            }

            int zoneId = Integer.parseInt(zoneIdRaw);

            if (pDao.existsZoneNameExceptId(zoneName, zoneId)) {
                response.sendRedirect("manage-zones?error=duplicate_name");
                return;
            }

            boolean updated = pDao.updateZone(zoneId, zoneName, description, capacity);
            if (updated) {
                response.sendRedirect("manage-zones?success=updated");
            } else {
                response.sendRedirect("manage-zones?error=update_failed");
            }

        } catch (NumberFormatException e) {
            response.sendRedirect("manage-zones?error=invalid_capacity");
        }
    }
}