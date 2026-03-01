package edu.javaweb;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.time.*;

public class BulletinStore {
    private static final List<Bulletin>  BULLETIN = Collections.synchronizedList(new ArrayList<>());    //只保證「單一操作」是安全的，不保證「整段複合操作」安全
    private static final AtomicInteger ID = new AtomicInteger(1);

    public static Bulletin add(String category, String subject, String content) {
            int id = ID.getAndIncrement();
            Bulletin b =new Bulletin(id, category,subject,content,LocalDateTime.now());
            BULLETIN.add(b);
            return b;
         }
   
   public static Bulletin find(int id) {
         synchronized (BULLETIN) {     //保證複合操作執行緒安全
               return BULLETIN.stream().filter(x->x.getId()==id).findFirst().orElse(null);
              }
         }
   public static boolean update(int id,String category,String subject,String content) {
          Bulletin b =find(id);
          if ( b == null ) {return false;}  
          b.setCategory(category);
          b.setSubject(subject);
          b.setContent(content);
          return true;
          }
    
    public static boolean delete(int id) {
             synchronized(BULLETIN) {
                    return BULLETIN.removeIf(b->b.getId()==id);
                   }
           }
     
    public static int totalCount() { return BULLETIN.size(); }
              
     public static List<Bulletin> page(int page, int pageSize) {
                 synchronized(BULLETIN) {
                      List<Bulletin> copy = new ArrayList<>(BULLETIN);
                      copy.sort(Comparator.comparing(Bulletin::getTodaytime).reversed());
                      int st = Math.max(0,(page-1) * pageSize);
                      int fi  = Math.min(copy.size(), st+pageSize);
                      if (st >= fi) return List.of();     //使用者要求沒有頁數時候會爆錯，這是保險，不超出
                      return copy.subList(st,fi);
                         }
              }
     public static int countSearch(String keyword){
           synchronized (BULLETIN){
               if (keyword==null || keyword.isBlank())  {return BULLETIN.size();}
               String kw=keyword.toLowerCase();
               int count=0;
               for(Bulletin b:BULLETIN){
                  if ((b.getCategory() != null && b.getCategory().toLowerCase().contains(kw))
                 || (b.getSubject()  != null && b.getSubject().toLowerCase().contains(kw))
                 || (b.getContent()  != null && b.getContent().toLowerCase().contains(kw))) {
                    count++;
                    }
               }
              return count;
         }
}
   public static List<Bulletin> searchAll(String keyword) {
        synchronized (BULLETIN) {
            if (keyword == null || keyword.isBlank()) {
                List<Bulletin> all = new ArrayList<>(BULLETIN);
                Collections.reverse(all);
                return all;
            }
            String kw = keyword.toLowerCase();
            List<Bulletin> list = new ArrayList<>();
            for (Bulletin b : BULLETIN) {
                if ((b.getCategory() != null && b.getCategory().toLowerCase().contains(kw))
                 || (b.getSubject()  != null && b.getSubject().toLowerCase().contains(kw))
                 || (b.getContent()  != null && b.getContent().toLowerCase().contains(kw))) {
                    list.add(b);
                }
            }
            Collections.reverse(list); // 最新在前
            return list;
  }
}
     public static boolean isNew(LocalDateTime todaytime) {
                  return Math.abs(Duration.between(todaytime, LocalDateTime.now()).toHours())<72;
        }
        public static void initDemoIfEmpty() {
              if(!BULLETIN.isEmpty()) return;
               add("系統","測試使用","沒內容喔");
               add("活動","測試使用","沒內容喔");
               add("聚會","測試使用","沒內容喔");
               }
       }
