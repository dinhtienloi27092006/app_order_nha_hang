package com.example.restaurant;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.example.restaurant.entity.Customer;
import com.example.restaurant.repository.CustomerRepository;

@SpringBootApplication
public class RestaurantApplication {

	public static void main(String[] args) {
		SpringApplication.run(RestaurantApplication.class, args);
	}

	@Bean
	CommandLineRunner createDefaultAdmin(CustomerRepository customerRepository) {
		return args -> {
			customerRepository.findByUsername("admin").ifPresent(customerRepository::delete);
			
			if (customerRepository.findByUsername("admin@gmail.com").isEmpty()) {
				Customer admin = new Customer();
				admin.setUsername("admin@gmail.com");
				admin.setPasswordHash(new BCryptPasswordEncoder().encode("admin"));
				admin.setFullName("Administrator");
				admin.setRole("ADMIN");
				customerRepository.save(admin);
			}
		};
	}

}
