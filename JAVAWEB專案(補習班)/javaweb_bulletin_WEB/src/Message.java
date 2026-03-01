package edu.javaweb;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Message implements Serializable {
  
    private final int id;
    private final String author;
     private final String content;
     private final LocalDateTime daytime;

     public Message(int id, String author, String content, LocalDateTime daytime) {
          
          this.id=id;
          this.author=author;
          this.content=content;
          this.daytime=daytime;
       }

       public int getId() {  return id;}
       public String getAuthor() {  return author;}
       public String getContent() {  return content;}
       public LocalDateTime getDaytime() {  return daytime;}
}