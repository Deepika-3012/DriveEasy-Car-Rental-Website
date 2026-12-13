
package Car.Rental.Website.controller;

import Car.Rental.Website.repository.BookingRepository;
import Car.Rental.Website.repository.CustomerRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookingReturnController {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;

    public BookingReturnController(
            BookingRepository bookingRepository,
            CustomerRepository customerRepository) {

        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
    }

    @PostMapping("/return-booking")
    public String returnBooking(
            @RequestParam int rentalId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (session.getAttribute("loggedInCustomer") == null) {
            return "redirect:/login";
        }

        String email = (String) session.getAttribute("loggedInCustomer");

        int customerId =
                customerRepository.findCustomerIdByEmail(email);

        int result =
                bookingRepository.returnBooking(rentalId, customerId);

        if (result > 0) {
            redirectAttributes.addFlashAttribute(
                    "message", "Car returned successfully!");
        } else {
            redirectAttributes.addFlashAttribute(
                    "message", "Car cannot be returned yet.");
        }

        return "redirect:/my-bookings";
    }
}