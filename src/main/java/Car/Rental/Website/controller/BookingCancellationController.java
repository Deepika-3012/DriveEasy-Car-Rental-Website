
package Car.Rental.Website.controller;

import Car.Rental.Website.repository.BookingRepository;
import Car.Rental.Website.repository.CustomerRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookingCancellationController {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;

    public BookingCancellationController(
            BookingRepository bookingRepository,
            CustomerRepository customerRepository) {

        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
    }

    @PostMapping("/cancel-booking")
    public String cancelBooking(
            @RequestParam int rentalId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (session.getAttribute("loggedInCustomer") == null) {
            return "redirect:/login";
        }

        String email = (String) session.getAttribute("loggedInCustomer");

        int customerId = customerRepository.findCustomerIdByEmail(email);

        int result = bookingRepository.cancelBooking(rentalId, customerId);

        if (result > 0) {
            redirectAttributes.addFlashAttribute(
                    "message", "Booking cancelled successfully!");
        } else {
            redirectAttributes.addFlashAttribute(
                    "message", "Booking cannot be cancelled.");
        }

        return "redirect:/my-bookings";
    }
}
