
package Car.Rental.Website.repository;

import java.util.List;

import Car.Rental.Website.model.Car;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CarRepository {

    private final JdbcTemplate jdbcTemplate;

    public CarRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Car> getAllCars() {

        String sql = "SELECT * FROM cars";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Car car = new Car();

            car.setCarId(rs.getInt("car_id"));
            car.setBrand(rs.getString("brand"));
            car.setModel(rs.getString("model"));
            car.setCategory(rs.getString("category"));
            car.setPricePerDay(rs.getDouble("price_per_day"));

            return car;
        });
    }

    public int findCarIdByName(String carName) {

        String sql = "SELECT car_id FROM cars WHERE CONCAT(brand, ' ', model) = ?";

        return jdbcTemplate.queryForObject(sql, Integer.class, carName);
    }

    public Car findById(int carId) {

        String sql = "SELECT * FROM cars WHERE car_id = ?";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {

            Car car = new Car();

            car.setCarId(rs.getInt("car_id"));
            car.setBrand(rs.getString("brand"));
            car.setModel(rs.getString("model"));
            car.setCategory(rs.getString("category"));
            car.setPricePerDay(rs.getDouble("price_per_day"));

            return car;
        }, carId);
    }
}
