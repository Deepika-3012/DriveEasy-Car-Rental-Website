
package Car.Rental.Website.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import Car.Rental.Website.model.Car;
import Car.Rental.Website.repository.BookingRepository;
import Car.Rental.Website.repository.CarRepository;
import Car.Rental.Website.repository.CustomerRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BookingController {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;

    public BookingController(
            BookingRepository bookingRepository,
            CarRepository carRepository,
            CustomerRepository customerRepository) {

        this.bookingRepository = bookingRepository;
        this.carRepository = carRepository;
        this.customerRepository = customerRepository;
    }

    @GetMapping("/booking")
    public String booking(
            @RequestParam int carId,
            Model model,
            HttpSession session) {

        if (session.getAttribute("loggedInCustomer") == null) {
            return "redirect:/login";
        }

        Car car = carRepository.findById(carId);

        model.addAttribute("car", car);

        return "booking";
    }

    @PostMapping("/booking")
    public String confirmBooking(
            @RequestParam int carId,
            @RequestParam LocalDate pickupDate,
            @RequestParam LocalDate returnDate,
            Model model,
            HttpSession session) {

        if (session.getAttribute("loggedInCustomer") == null) {
            return "redirect:/login";
        }

        Car car = carRepository.findById(carId);

        long rentalDays = ChronoUnit.DAYS.between(
                pickupDate, returnDate);

        if (rentalDays <= 0) {
            model.addAttribute("car", car);
            model.addAttribute(
                    "error", "Return date must be after pickup date.");

            return "booking";
        }

        if (pickupDate.isBefore(LocalDate.now())) {
            model.addAttribute("car", car);
            model.addAttribute(
                    "error", "Pickup date cannot be in the past.");

            return "booking";
        }

        int customerId = customerRepository.findCustomerIdByEmail(
                (String) session.getAttribute("loggedInCustomer"));

        int dailyRate = (int) car.getPricePerDay();

        long totalAmount = rentalDays * dailyRate;

        bookingRepository.saveBooking(
                carId,
                customerId,
                (int) rentalDays,
                totalAmount,
                pickupDate
        );

        model.addAttribute("carName",
                car.getBrand() + " " + car.getModel());
        model.addAttribute("pickupDate", pickupDate);
        model.addAttribute("returnDate", returnDate);
        model.addAttribute("rentalDays", rentalDays);
        model.addAttribute("dailyRate", dailyRate);
        model.addAttribute("totalAmount", totalAmount);

        return "booking-summary";
    }
}
