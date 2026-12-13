
package Car.Rental.Website.controller;

import Car.Rental.Website.repository.CarRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CarsController {

    private final CarRepository carRepository;

    public CarsController(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @GetMapping("/cars")
    public String cars(Model model) {

        model.addAttribute("cars", carRepository.getAllCars());

        return "cars";
    }
}
