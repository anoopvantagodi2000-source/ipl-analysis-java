package printer;

import java.util.*;
import java.util.stream.Collectors;


public class Printer{

    public static void print(TreeMap<String, Integer> map) {
        Map<String,Integer> sortedMap = new LinkedHashMap<>();
        List<Map.Entry<String,Integer>> li = new ArrayList<>(map.entrySet());
        li.sort(Map.Entry.comparingByValue());
        for(Map.Entry<String,Integer> entry: li){
            sortedMap.put(entry.getKey(),entry.getValue());
        }
        System.out.println(sortedMap);
    }

}
