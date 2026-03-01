package edu.javaweb;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import java.time.LocalDateTime;

public class MessageStore {
     private static final List<Message> MESSAGES =Collections.synchronizedList(new ArrayList<>());
     private static final AtomicInteger ID = new AtomicInteger(1); //換成資料庫就不用這個

         public static void add(String author, String content) {
             int id = ID.getAndIncrement();
             Message m =new Message(id, author, content, LocalDateTime.now());
             MESSAGES.add(m);
          }
           public static boolean delete(int id,String author) {
                if(author==null) {
                    return false;
                  }
                 synchronized(MESSAGES) {
                         return MESSAGES.removeIf( m->m.getId() ==id && author.equals( m.getAuthor() ) );
                   }

             }    
           public static List<Message> all() {
               
                  synchronized(MESSAGES) {
                         List<Message> copy =new ArrayList<>(MESSAGES);
                          Collections.reverse(copy);
                          return copy;
                         }
              }
}