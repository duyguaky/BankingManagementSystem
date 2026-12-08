package com.bank.model;

import com.bank.exception.InvalidCustomerException;

public class Customer {

    private final String customerId;
    private String firstName;
    private String lastName;
    private String email;

    public Customer(String customerId,
                    String firstName,
                    String lastName,
                    String email) {

        validateText(customerId, "Customer ID");
        validateText(firstName, "First name");
        validateText(lastName, "Last name");
        validateText(email, "Email");

        this.customerId = customerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setFirstName(String firstName) {

        validateText(firstName, "First name");

        this.firstName = firstName;
    }

    public void setLastName(String lastName) {

        validateText(lastName, "Last name");

        this.lastName = lastName;
    }

    public void setEmail(String email) {

        validateText(email, "Email");

        this.email = email;
    }

    private void validateText(String value, String fieldName) {

        if (value == null || value.isBlank()) {

            throw new InvalidCustomerException(
                fieldName + " cannot be null or blank."
            );
        }
    }
}