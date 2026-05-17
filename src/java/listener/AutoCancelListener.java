package listener;

import dal.BookingDAO;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AutoCancelListener implements ServletContextListener {
    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        scheduler = Executors.newSingleThreadScheduledExecutor();
        // Chạy nhiệm vụ mỗi 5 phút (300 giây)
        scheduler.scheduleAtFixedRate(() -> {
            try {
                BookingDAO dao = new BookingDAO();
                dao.clearLateBookings();
            } catch (Exception e) {
                System.out.println("Lỗi trong AutoCancelListener: " + e.getMessage());
            }
        }, 0, 5, TimeUnit.MINUTES);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }
}
