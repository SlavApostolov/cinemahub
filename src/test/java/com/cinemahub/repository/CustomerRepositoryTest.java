package com.cinemahub.repository;

import com.cinemahub.entity.Customer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@ActiveProfiles("test")
class CustomerRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void savedCustomerCanBeFoundByEmail() {
        Customer customer = new Customer();
        customer.setName("Ivan");
        customer.setEmail("ivan@example.com");
        customerRepository.save(customer);

        Customer found = customerRepository.findByEmail("ivan@example.com").orElseThrow();

        assertEquals("Ivan", found.getName());
    }

    @Test
    void duplicateEmailIsRejected() {
        Customer first = new Customer();
        first.setName("Maria");
        first.setEmail("maria@example.com");
        customerRepository.saveAndFlush(first);

        Customer second = new Customer();
        second.setName("Another Maria");
        second.setEmail("maria@example.com");

        assertThrows(DataIntegrityViolationException.class,
                () -> customerRepository.saveAndFlush(second));
    }
}
