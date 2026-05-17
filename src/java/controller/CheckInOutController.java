package controller;

import dal.ParkingDAO;
import dal.PaymentDAO;
import dal.SessionDAO;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ParkingSession;
import model.ParkingSpot;
import model.Payment;

@WebServlet(name = "CheckInOutController", urlPatterns = {"/check-in-out"})
public class CheckInOutController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        jakarta.servlet.http.HttpSession session = request.getSession();
        model.User account = (model.User) session.getAttribute("account");

        if (account == null || account.getRole().getRoleID() == 3) {
            response.sendRedirect("dashboard");
            return;
        }

        SessionDAO sDao = new SessionDAO();
        ParkingDAO pDao = new ParkingDAO();

        List<ParkingSession> parkedVehicles = sDao.getCurrentlyParked();
        List<ParkingSession> sessionHistory = sDao.getCompletedSessions();

        request.setAttribute("parkedVehicles", parkedVehicles);
        request.setAttribute("sessionHistory", sessionHistory);
        List<model.ParkingZone> zones = pDao.getAllZones();
        for (model.ParkingZone zone : zones) {
            zone.setSpots(pDao.getEmptySpotsByZoneId(zone.getZoneID()));
        }
        request.setAttribute("zones", zones);

        request.getRequestDispatcher("checkin_out.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        jakarta.servlet.http.HttpSession session = request.getSession();
        model.User account = (model.User) session.getAttribute("account");

        if (account == null || account.getRole().getRoleID() == 3) {
            response.sendRedirect("dashboard");
            return;
        }

        String action = request.getParameter("action");
        SessionDAO sDao = new SessionDAO();

        try {
            if (action != null) {
                if ("checkin".equals(action)) {
                    String licensePlate = request.getParameter("licensePlate");
                    String spotIdRaw = request.getParameter("spotId");

                    if (licensePlate == null || licensePlate.trim().isEmpty()) {
                        response.sendRedirect("check-in-out?error=empty_plate");
                        return;
                    }

                    licensePlate = licensePlate.trim().toUpperCase();

                    // Ví dụ hợp lệ: 29A-12345 hoặc 51H-999.99
                    if (!licensePlate.matches("^[0-9]{2}[A-Z]{1,2}-[0-9]{4,5}(\\.[0-9]{2})?$")) {
                        response.sendRedirect("check-in-out?error=invalid_plate_format");
                        return;
                    }

                    int spotId = Integer.parseInt(spotIdRaw);

                    String result = sDao.checkInVehicleWithMessage(spotId, licensePlate);

                    if ("checkin_success".equals(result)) {
                        response.sendRedirect("check-in-out?success=checkin_success");
                        return;
                    } else {
                        response.sendRedirect("check-in-out?error=" + result);
                        return;
                    }

                } else if ("checkout".equals(action)) {
                    String sessionIdRaw = request.getParameter("sessionId");
                    int sessionId = Integer.parseInt(sessionIdRaw);

                    ParkingSession parkingSession = sDao.getSessionById(sessionId);
                    if (parkingSession == null) {
                        response.sendRedirect("check-in-out?error=session_not_found");
                        return;
                    }

                    double fee = calculateFee(parkingSession);
                    boolean success = sDao.checkOutVehicle(sessionId, fee);

                    if (success) {
                        PaymentDAO payDao = new PaymentDAO();
                        Payment payment = new Payment(0, sessionId, 0, fee, "Cash", null, "Success");
                        payDao.createPayment(payment);
                        response.sendRedirect("check-in-out?success=checkout_success");
                        return;
                    } else {
                        response.sendRedirect("check-in-out?error=checkout_failed");
                        return;
                    }
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Lỗi parse số ở check-in/check-out: " + e.getMessage());
            response.sendRedirect("check-in-out?error=invalid_number");
            return;
        } catch (Exception e) {
            System.out.println("Lỗi xử lý check-in/check-out: " + e.getMessage());
            response.sendRedirect("check-in-out?error=system_error");
            return;
        }

        response.sendRedirect("check-in-out?success=1");
    }

    private double calculateFee(ParkingSession parkingSession) {
        if (parkingSession == null || parkingSession.getTimeIn() == null) {
            return 0;
        }

        Date now = new Date();
        long diffMillis = now.getTime() - parkingSession.getTimeIn().getTime();

        if (diffMillis <= 0) {
            return 0;
        }

        ParkingDAO pDao = new ParkingDAO();
        ParkingSpot spot = pDao.getSpotById(parkingSession.getSpotID());

        if (spot == null || spot.getType() == null) {
            return 0;
        }

        double pricePerHour = pDao.getPriceByType(spot.getType());
        if (pricePerHour <= 0) {
            return 0;
        }

        double minutes = diffMillis / (1000.0 * 60.0);

        long blocks = Math.max(1, (long) Math.ceil(minutes / 30.0));
        double pricePerBlock = pricePerHour / 2.0;

        return blocks * pricePerBlock;
    }
}
