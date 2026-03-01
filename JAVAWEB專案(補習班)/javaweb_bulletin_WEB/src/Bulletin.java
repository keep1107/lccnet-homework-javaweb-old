package edu.javaweb;

import java.time.LocalDateTime;

  public class Bulletin {
     private final int id;
     private String category;
     private String subject;
     private String content;
     private final LocalDateTime todaytime;
     
    public Bulletin(int id,String category,String subject,String content, LocalDateTime todaytime) {
            
          this.id=id;
          this.category = category;
          this.subject = subject;
          this.content = content;
          this.todaytime = todaytime;

     } 
     public int getId() { return id; }
     public String getCategory(){ return category; }
     public String getSubject() { return subject; }
     public String getContent() { return content; }    
     public LocalDateTime getTodaytime() { return todaytime; }

     public void setCategory(String category){ this.category=category; }
     public void setSubject(String subject){ this.subject=subject; }
     public void setContent(String content){ this.content=content; }
   
}
