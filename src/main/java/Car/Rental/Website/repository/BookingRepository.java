
package Car.Rental.Website.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BookingRepository {

    private final JdbcTemplate jdbcTemplate;

    public BookingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Save a new booking
    public void saveBooking(
            int carId,
            int customerId,
            int rentalDays,
            double totalCost,
            LocalDate rentalDate) {

        String sql = "INSERT INTO rentals (car_id, customer_id, rental_days, total_cost, rental_date) VALUES (?, ?, ?, ?, ?)";

        jdbcTemplate.update(sql, carId, customerId, rentalDays, totalCost, rentalDate);
    }

    // Get all bookings of a particular customer
    public List<Map<String, Object>> getBookingsByCustomer(int customerId) {

        String sql = "SELECT r.rental_id, c.brand, c.model, " +
                     "r.rental_date, r.rental_days, " +
                     "DATE_ADD(r.rental_date, INTERVAL r.rental_days DAY) AS return_date, " +
                     "r.total_cost, r.return_status " +
                     "FROM rentals r " +
                     "JOIN cars c ON r.car_id = c.car_id " +
                     "WHERE r.customer_id = ? " +
                     "ORDER BY r.rental_id DESC";

        return jdbcTemplate.queryForList(sql, customerId);
    }

    // Cancel booking
    public int cancelBooking(int rentalId, int customerId) {

        String sql = "UPDATE rentals SET return_status = 'cancelled' " +
                     "WHERE rental_id = ? " +
                     "AND customer_id = ? " +
                     "AND rental_date > CURDATE() " +
                     "AND return_status = 'rented'";

        return jdbcTemplate.update(sql, rentalId, customerId);
    }

    // Mark booking as returned
    public int returnBooking(int rentalId, int customerId) {

        String sql = "UPDATE rentals SET return_status = 'returned' " +
                     "WHERE rental_id = ? " +
                     "AND customer_id = ? " +
                     "AND return_status = 'rented' " +
                     "AND DATE_ADD(rental_date, INTERVAL rental_days DAY) <= CURDATE()";

        return jdbcTemplate.update(sql, rentalId, customerId);
    }
}
