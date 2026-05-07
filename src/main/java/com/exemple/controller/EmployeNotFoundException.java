package com.exemple.controller;

public class EmployeNotFoundException extends RuntimeException {
    public EmployeNotFoundException(String message) {
        super(message);
    }

    public EmployeNotFoundException(Long id) {
        super("Employé non trouvé avec l'id : " + id);
    }
}