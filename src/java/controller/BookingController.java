package controller;

import dal.BookingDAO;
import dal.ParkingDAO;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Booking;
import model.ParkingSpot;
import model.User;

@WebServlet(name = "BookingController", urlPatterns = {"/booking"})
public class BookingController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");
        if (account == null) {
            response.sendRedirect("login");
            return;
        }

        BookingDAO bDao = new BookingDAO();
        ParkingDAO pDao = new ParkingDAO();
        String action = request.getParameter("action");

        if (action != null) {
            try {
                int bookingId = Integer.parseInt(request.getParameter("id"));
                Booking b = bDao.getBookingById(bookingId);

                if (b != null) {
                    // Admin + Staff được duyệt
                    if ("confirm".equals(action)
                            && (account.getRole().getRoleID() == 1 || account.getRole().getRoleID() == 2)) {
                        bDao.updateBookingStatus(bookingId, "Confirmed");

                    // Admin + Staff được từ chối
                    } else if ("reject".equals(action)
                            && (account.getRole().getRoleID() == 1 || account.getRole().getRoleID() == 2)) {
                        bDao.updateBookingStatus(bookingId, "Rejected");
                        pDao.updateSpotStatus(b.getSpotID(), "Empty");

                    // Customer tự hủy booking của mình
                    } else if ("cancel".equals(action)
                            && account.getRole().getRoleID() == 3) {

                        // Chỉ được hủy booking của chính mình
                        if (b.getUserID() != account.getUserID()) {
                            response.sendRedirect("booking?error=forbidden");
                            return;
                        }

                        // Chỉ hủy khi booking đang Pending hoặc Confirmed
                        if ("Pending".equalsIgnoreCase(b.getStatus())
                                || "Confirmed".equalsIgnoreCase(b.getStatus())) {
                            bDao.updateBookingStatus(bookingId, "Cancelled");
                            pDao.updateSpotStatus(b.getSpotID(), "Empty");
                        }

                    // Chỉ Admin mới được xóa
                    } else if ("delete".equals(action)
                            && account.getRole().getRoleID() == 1) {
                        bDao.deleteBooking(bookingId);
                        pDao.updateSpotStatus(b.getSpotID(), "Empty");
                    }
                }
            } catch (Exception e) {
                System.out.println("Lỗi xử lý booking action: " + e.getMessage());
            }

            response.sendRedirect("booking");
            return;
        }

        List<Booking> myBookings;
        if (account.getRole().getRoleID() == 1 || account.getRole().getRoleID() == 2) {
            myBookings = bDao.getAllBookings();
        } else {
            myBookings = bDao.getBookingsByUserId(account.getUserID());
        }

        request.setAttribute("myBookings", myBookings);

        List<model.ParkingZone> zones = pDao.getAllZones();
        for (model.ParkingZone zone : zones) {
            zone.setSpots(pDao.getSpotsByZoneId(zone.getZoneID()));
        }
        request.setAttribute("zones", zones);

        request.getRequestDispatcher("booking.jsp").forward(request, response);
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

        try {
            int spotId = Integer.parseInt(request.getParameter("spotId"));
            String licensePlate = request.getParameter("licensePlate");
            String startTimeRaw = request.getParameter("startTime");
            String endTimeRaw = request.getParameter("endTime");

            if (licensePlate == null || licensePlate.trim().isEmpty()) {
                response.sendRedirect("booking?error=empty_plate");
                return;
            }
            licensePlate = licensePlate.trim();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
            sdf.setLenient(false);

            Date startTime = sdf.parse(startTimeRaw);
            Date endTime = sdf.parse(endTimeRaw);
            Date now = new Date();

            if (startTime.before(now)) {
                response.sendRedirect("booking?error=start_in_past");
                return;
            }

            if (!endTime.after(startTime)) {
                response.sendRedirect("booking?error=invalid_time");
                return;
            }

            ParkingDAO pDao = new ParkingDAO();
            ParkingSpot spot = pDao.getSpotById(spotId);

            if (spot == null) {
                response.sendRedirect("booking?error=invalid_spot");
                return;
            }

            if (!"Empty".equalsIgnoreCase(spot.getStatus())) {
                response.sendRedirect("booking?error=spot_not_available");
                return;
            }

            BookingDAO bookingDao = new BookingDAO();

            // Check trùng giờ booking trên cùng spot
            if (bookingDao.hasOverlappingBooking(spotId, startTime, endTime)) {
                response.sendRedirect("booking?error=overlap_time");
                return;
            }

            Booking booking = new Booking(
                    0,
                    account.getUserID(),
                    spotId,
                    licensePlate,
                    startTime,
                    endTime,
                    "Pending",
                    null
            );

            boolean created = bookingDao.createBooking(booking);
            if (!created) {
                response.sendRedirect("booking?error=create_failed");
                return;
            }

        } catch (NumberFormatException e) {
            System.out.println("Lỗi spotId: " + e.getMessage());
            response.sendRedirect("booking?error=invalid_spot");
            return;

        } catch (ParseException e) {
            System.out.println("Lỗi convert định dạng DateTime Booking: " + e.getMessage());
            response.sendRedirect("booking?error=invalid_datetime");
            return;

        } catch (Exception e) {
            System.out.println("Lỗi tạo booking: " + e.getMessage());
            response.sendRedirect("booking?error=system_error");
            return;
        }

        response.sendRedirect("booking?success=created");
    }
}