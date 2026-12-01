package com.gymcrm.model;

 public abstract class User {
     private String firstName;
     private String lastName;
     private String username;
     private String password;
     private boolean isActive;
    private Integer userId;

      protected User (String firstName, String lastName, String username,String password,boolean isActive,Integer userId){
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.isActive = isActive;
        this.userId = userId;
      }

      protected User (){}

     public String getFirstName() {
         return firstName;
     }

     public String getLastName() {
         return lastName;
     }

     public String getPassword() {
         return password;
     }

     public String getUsername() {
         return username;
     }

     public Integer getUserId() {
         return userId;
     }

     public boolean isActive() {
         return isActive;
     }

     public void setActive(boolean active) {
         isActive = active;
     }

     public void setFirstName(String firstName) {
         this.firstName = firstName;
     }

     public void setLastName(String lastName) {
         this.lastName = lastName;
     }

     public void setPassword(String password) {
         this.password = password;
     }

     public void setUsername(String username) {
         this.username = username;
     }

     public void setUserId(Integer userId) {
         this.userId = userId;
     }

     public void mensaje(){}

 }
