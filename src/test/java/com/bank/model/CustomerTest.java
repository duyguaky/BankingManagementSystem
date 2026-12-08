package com.bank.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.bank.exception.InvalidCustomerException;

public class CustomerTest {

    private Customer customer;

    @BeforeEach
    void setUp() {

        customer = new Customer(
            "C001", "Ali", "Yilmaz", "ali@example.com"
        );
    }

    @Test
    void testCustomerCreation() {

        assertEquals("C001", customer.getCustomerId());
        assertEquals("Ali", customer.getFirstName());
        assertEquals("Yilmaz", customer.getLastName());
        assertEquals("ali@example.com", customer.getEmail());
    }

    @Test
    void testSetFirstName() {

        customer.setFirstName("Mehmet");

        assertEquals("Mehmet", customer.getFirstName());
    }

    @Test
    void testSetLastName() {

        customer.setLastName("Demir");

        assertEquals("Demir", customer.getLastName());
    }

    @Test
    void testSetEmail() {

        customer.setEmail("new@example.com");

        assertEquals("new@example.com", customer.getEmail());
    }

    @Test
    void testNullCustomerId() {

        assertThrows(InvalidCustomerException.class, () ->
            new Customer(
                null, "Ali", "Yilmaz", "ali@example.com")
        );
    }

    @Test
    void testBlankCustomerId() {

        assertThrows(InvalidCustomerException.class, () ->
            new Customer(
                "   ", "Ali", "Yilmaz", "ali@example.com")
        );
    }

    @Test
    void testNullFirstName() {

        assertThrows(InvalidCustomerException.class, () ->
            new Customer(
                "C001", null, "Yilmaz", "ali@example.com")
        );
    }

    @Test
    void testBlankFirstName() {

        assertThrows(InvalidCustomerException.class, () ->
            new Customer(
                "C001", "   ", "Yilmaz", "ali@example.com")
        );
    }

    @Test
    void testNullLastName() {

        assertThrows(InvalidCustomerException.class, () ->
            new Customer(
                "C001", "Ali", null, "ali@example.com")
        );
    }

    @Test
    void testBlankLastName() {

        assertThrows(InvalidCustomerException.class, () ->
            new Customer(
                "C001", "Ali", "   ", "ali@example.com")
        );
    }

    @Test
    void testNullEmail() {

        assertThrows(InvalidCustomerException.class, () ->
            new Customer(
                "C001", "Ali", "Yilmaz", null)
        );
    }

    @Test
    void testBlankEmail() {

        assertThrows(InvalidCustomerException.class, () ->
            new Customer(
                "C001", "Ali", "Yilmaz", "   ")
        );
    }

    @Test
    void testSetNullFirstName() {

        assertThrows(InvalidCustomerException.class, () ->
            customer.setFirstName(null)
        );

        assertEquals("Ali", customer.getFirstName());
    }

    @Test
    void testSetBlankFirstName() {

        assertThrows(InvalidCustomerException.class, () ->
            customer.setFirstName("   ")
        );

        assertEquals("Ali", customer.getFirstName());
    }

    @Test
    void testSetNullLastName() {

        assertThrows(InvalidCustomerException.class, () ->
            customer.setLastName(null)
        );

        assertEquals("Yilmaz", customer.getLastName());
    }

    @Test
    void testSetBlankLastName() {

        assertThrows(InvalidCustomerException.class, () ->
            customer.setLastName("   ")
        );

        assertEquals("Yilmaz", customer.getLastName());
    }

    @Test
    void testSetNullEmail() {

        assertThrows(InvalidCustomerException.class, () ->
            customer.setEmail(null)
        );

        assertEquals("ali@example.com", customer.getEmail());
    }

    @Test
    void testSetBlankEmail() {

        assertThrows(InvalidCustomerException.class, () ->
            customer.setEmail("   ")
        );

        assertEquals("ali@example.com", customer.getEmail());
    }
}