
package Car.Rental.Website.repository;

import Car.Rental.Website.model.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveCustomer(Customer customer) {

        String sql = "INSERT INTO customers (name, phone, license_number, email, password) VALUES (?, ?, ?, ?, ?)";

        jdbcTemplate.update(
            sql,
            customer.getName(),
            customer.getPhone(),
            customer.getLicenseNumber(),
            customer.getEmail(),
            customer.getPassword()
        );
    }

    public Customer findByEmail(String email) {

        String sql = "SELECT * FROM customers WHERE email = ?";

        return jdbcTemplate.query(
            sql,
            rs -> {
                if (rs.next()) {

                    Customer customer = new Customer();

                    customer.setCustomerId(rs.getInt("customer_id"));
                    customer.setName(rs.getString("name"));
                    customer.setPhone(rs.getString("phone"));
                    customer.setLicenseNumber(rs.getString("license_number"));
                    customer.setEmail(rs.getString("email"));
                    customer.setPassword(rs.getString("password"));

                    return customer;
                }

                return null;
            },
            email
        );
    }

    public int findCustomerIdByEmail(String email) {

        String sql = "SELECT customer_id FROM customers WHERE email = ?";

        return jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                email
        );
    }
}
