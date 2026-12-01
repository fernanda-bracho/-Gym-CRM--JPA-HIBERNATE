package com.gymcrm.model;

public class Trainee extends User {
    private String dateOfBirth;
    private String address;


    public Trainee(String firstName, String lastName, String username, String password, boolean isActive,int userId) {
        super(firstName, lastName, username, password, isActive, userId);
        this.dateOfBirth = dateOfBirth;
        this.address = address;
    }

    public Trainee() {
    }

    public String getAddress() {
        return address;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    @Override
    public void mensaje() {
        System.out.println("SALUDO SOY UN OBJETO DEL TIPO TRAINEE");
    }
}

