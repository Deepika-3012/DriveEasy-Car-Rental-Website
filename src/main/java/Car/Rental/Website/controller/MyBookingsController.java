
package Car.Rental.Website.controller;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import Car.Rental.Website.repository.BookingRepository;
import Car.Rental.Website.repository.CustomerRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MyBookingsController {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;

    public MyBookingsController(
            BookingRepository bookingRepository,
            CustomerRepository customerRepository) {

        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
    }

    @GetMapping("/my-bookings")
    public String myBookings(HttpSession session, Model model) {

        if (session.getAttribute("loggedInCustomer") == null) {
            return "redirect:/login";
        }

        String email =
                (String) session.getAttribute("loggedInCustomer");

        int customerId =
                customerRepository.findCustomerIdByEmail(email);

        List<Map<String, Object>> bookings =
                bookingRepository.getBookingsByCustomer(customerId);

        for (Map<String, Object> booking : bookings) {

            Date rentalDate =
                    (Date) booking.get("rental_date");

            LocalDate pickupDate = rentalDate.toLocalDate();

            int rentalDays =
                    ((Number) booking.get("rental_days")).intValue();

            LocalDate returnDate =
                    pickupDate.plusDays(rentalDays);

            String status =
                    (String) booking.get("return_status");

            boolean canCancel =
                    "rented".equals(status)
                    && pickupDate.isAfter(LocalDate.now());

            boolean canReturn =
                    "rented".equals(status)
                    && !returnDate.isAfter(LocalDate.now());

            booking.put("canCancel", canCancel);
            booking.put("canReturn", canReturn);
        }

        model.addAttribute("bookings", bookings);

        return "my-bookings";
    }
}