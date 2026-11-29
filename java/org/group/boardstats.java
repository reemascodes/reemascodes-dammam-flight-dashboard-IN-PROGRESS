package org.group;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class boardstats {
    private int total= 0;
    private int delayed =0;
    private int cancelled = 0;
    private int totaldelayedmins = 0;

    private Map<String, Integer> perline = new HashMap<>();

    public boardstats(List<boardentry> board) {
        for (boardentry e: board){
            if(e.isCodeshare()){
                continue;
            } total++;
            if(e.getDelay() != null && e.getDelay() >0){
                delayed++;
                totaldelayedmins += e.getDelay();
            }
            if ("cancelled".equals(e.getStatus())) {
                cancelled++;
            }
            String airline = e.getAirline();
            if( airline != null){
                int currentCount = perline.getOrDefault(airline, 0);
                perline.put(airline, currentCount + 1);
            }
        }
    }
    public int getTotal(){
        return total;
    }public int getDelayed(){
        return delayed;
    }public int getCancelled() {
        return cancelled;
    } public Map<String, Integer> getPerline(){
        return perline;
    }
    public double getAverageDelay() {
        if (delayed ==0){
            return 0;
        }
        double averagedelays = 1.0 * totaldelayedmins / delayed;
        return averagedelays;
    }

}
