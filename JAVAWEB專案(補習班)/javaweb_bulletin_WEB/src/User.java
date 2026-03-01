package edu.javaweb;

import java.io.*;

public class User implements Serializable {
       private final String username;
       private String yourname;
       private  String gender;
       private String password;
       private String country;
       private String birthday;
       private String phone;
       private String email;
    
    public User(String username , String yourname , String gender  , String  password ,  String country , String birthday, String phone, String email)  {
   
           this.username = username;
           this.yourname = yourname;
           this.gender = gender;
           this.password =  password;
           this.country = country;
           this.birthday = birthday;
           this.phone = phone;
           this.email  = email;
   }
      public void setPassword(String password) { this.password = password; }
       
       public void setYourname(String yourname) { this.yourname = yourname; }

       public void setGender(String gender) { this.gender = gender; }

      public void setCountry(String country)  {  this.country = country; }
  
      public void setBirthday(String birthday)  { this.birthday = birthday; }

      public void setPhone(String phone)  {  this.phone = phone;  }
      
      public void setEmail(String email) { this.email = email; }


      public String getUsername() { return username; }

       public String getYourname() { return yourname; }

       public String getGender() { return gender; }

      public String getPassword() { return password; }
     
      public String getCountry() { return country; }

      public String getBirthday() { return birthday; }

      public String getPhone() { return phone; }

     public String getEmail() { return email; }

}
