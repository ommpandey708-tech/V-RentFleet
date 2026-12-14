import java.sql.Connection;
import java.sql.PreparedStatement;

// Multithreading: Background daemon thread flagging overdue rentals
public class OverdueMonitor extends Thread {
    public OverdueMonitor() {
        setDaemon(true);
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try (Connection c = FleetService.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "UPDATE rentals SET status='OVERDUE' WHERE status='ACTIVE' AND end_date < CURDATE()")) {
                ps.executeUpdate();
                Thread.sleep(30000);
            } catch (InterruptedException e) {
                break;
            } catch (Exception ignored) {
                try {
                    Thread.sleep(30000);
                } catch (InterruptedException ie) {
                    break;
                }
            }
        }
    }
}
