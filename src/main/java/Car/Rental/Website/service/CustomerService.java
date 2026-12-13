
package Car.Rental.Website.service;

import Car.Rental.Website.model.Customer;
import Car.Rental.Website.repository.CustomerRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public void registerCustomer(Customer customer) {

        String encodedPassword = passwordEncoder.encode(customer.getPassword());

        customer.setPassword(encodedPassword);

        customerRepository.saveCustomer(customer);
    }

    public boolean loginCustomer(String email, String password) {

        Customer customer = customerRepository.findByEmail(email);

        if (customer == null) {
            return false;
        }

        return passwordEncoder.matches(password, customer.getPassword());
    }
}
