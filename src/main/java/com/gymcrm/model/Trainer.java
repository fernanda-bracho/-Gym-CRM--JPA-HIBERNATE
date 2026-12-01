package com.gymcrm.model;

public class Trainer extends User{
    private String specialization;


    public Trainer(String firstName, String lastName, String username,String password,boolean isActive,String specialization, int userId){
        super (firstName,lastName,username,password,isActive,userId);
        this.specialization = specialization;
    }

    public Trainer (){}

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    @Override
    public void mensaje() {
        System.out.println("SALUDO SOY UN OBJETO DEL TIPO TRAINER");
    }
}


