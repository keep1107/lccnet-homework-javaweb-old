package edu.javaweb;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class UserStore {
    
    private static final Map<String, User> USERS =new ConcurrentHashMap<>();

     public static boolean exists(String username) {  return USERS.containsKey(username); }
       
     public static void save(User user)  { USERS.put(user.getUsername(),user);    }
   
     public static User find(String username) {   return USERS.get(username); }

      public static boolean validate(String username, String password) { 
      
       User u  = USERS.get(username);
       
       return u != null && u.getPassword().equals(password);
 
   }
}