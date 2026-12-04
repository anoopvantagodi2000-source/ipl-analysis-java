package analysis;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Array;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class Analysis {
    private final Path matches;
    private final Path deliveries;
    public Analysis(){
        matches = Path.of("src","main","resources","matches.csv");
        deliveries = Path.of("src","main","resources","deliveries.csv");
    }

    public ArrayList<ArrayList<String>> readCSVFile(Path path) throws IOException{
        ArrayList<ArrayList<String>> values = new ArrayList<>();
        try(BufferedReader br = new BufferedReader(new FileReader(path.toString()))) {
            String line = br.readLine(); // header
            while((line = br.readLine()) != null){
                String[] val = line.split(",");
                ArrayList<String> cols = new ArrayList<>(List.of(val));
                values.add(cols);
            }
        }catch (IOException io){
            throw new IOException(io.getMessage());
        }
        return values;
    }

    public TreeMap<String,Integer> findMatchesPlayedPerSeason(){
        TreeMap<String,Integer> matchesPlayedPerSeasonResult = new TreeMap<>();
        try {
            ArrayList<ArrayList<String>> values = readCSVFile(matches);
            for(ArrayList<String> matches : values){
                String year = matches.get(1);
                matchesPlayedPerSeasonResult.put(year, matchesPlayedPerSeasonResult.getOrDefault(year,0) + 1);
            }
        }catch (IOException io){
            System.out.println(io.getMessage());
        }
       return matchesPlayedPerSeasonResult;

    }
    private HashSet<String> getMatchIds(String year) throws IOException{
        HashSet<String> ids = new HashSet<>();
        try {
            ArrayList<ArrayList<String>> values = readCSVFile(matches);
            for(ArrayList<String> matches : values){
                String season = matches.get(1);
                if(year.equals(season)){
                    ids.add(matches.get(0));
                }
            }
        }
        catch (IOException io){
            throw new IOException(io.getMessage());
        }
        return ids;
    }

    public TreeMap<String,Integer> findNumberOfMatchesWonByEachTeam(){
        TreeMap<String,Integer> numberOfMatchesWonByEachTeamResult= new TreeMap<>();
        try{
            ArrayList<ArrayList<String>> values = readCSVFile(matches);
            for(ArrayList<String> matches: values){
                String winner = matches.get(10);
                if (winner.isBlank()) continue;
                numberOfMatchesWonByEachTeamResult.put(winner,numberOfMatchesWonByEachTeamResult.getOrDefault(winner,0) + 1);
            }
        }catch (IOException io){
            System.out.println(io.getMessage());
        }
        return numberOfMatchesWonByEachTeamResult;
    }

    public TreeMap<String,Integer> findExtraRunsConcededByBowlingTeam(){
        TreeMap<String,Integer> findExtraRunsConcededByBowlingTeamResult = new TreeMap<>();
        try {
            String season = "2016";
            HashSet<String> ids = getMatchIds(season);
            ArrayList<ArrayList<String>> values = readCSVFile(deliveries);
            for (ArrayList<String> deliveries: values){
                String id = deliveries.getFirst();
                if (!id.isBlank() && ids.contains(id)){
                    String team = deliveries.get(3);
                    String extraRuns = deliveries.get(16);
                    if (team.isBlank() || extraRuns.isBlank()) continue;
                    findExtraRunsConcededByBowlingTeamResult.put(team,
                            findExtraRunsConcededByBowlingTeamResult.getOrDefault(team,0) + Integer.parseInt(extraRuns));

                }
            }

        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
        return findExtraRunsConcededByBowlingTeamResult;
    }

    public  Map<String, Double> findTopEconomicalBowlerInGivenYear(){
        TreeMap<String,int[]> economicalBowlerResult = new TreeMap<>();
        try {
            String season = "2015";
            HashSet<String> ids = getMatchIds(season);
            ArrayList<ArrayList<String>> values  = readCSVFile(deliveries);
            for(ArrayList<String> deliveries: values){
                String id = deliveries.getFirst();
                String bowler = deliveries.get(8);
                if (id.isBlank() || bowler.isBlank()) continue;
                String totalRuns = deliveries.get(17);
                String byeRuns =  deliveries.get(11);
                String legByRuns = deliveries.get(12);
                String wideRuns = deliveries.get(10);
                String noBallRuns = deliveries.get(13);
                int bowlerConceded = Integer.parseInt(totalRuns) - Integer.parseInt(legByRuns) - Integer.parseInt(byeRuns);
                if (!economicalBowlerResult.containsKey(bowler)){
                    economicalBowlerResult.put(bowler,new int[2]);
                }
                int count = (Integer.parseInt(wideRuns) > 0 || Integer.parseInt(noBallRuns) > 0 ) ? 0: 1;
                int[] point = new int[] {economicalBowlerResult.get(bowler)[0] + bowlerConceded,economicalBowlerResult
                        .get(bowler)[1] + count };
                economicalBowlerResult.put(bowler,point);

            }
        }catch (IOException io){
            System.out.println();
        }
        TreeMap<String,Double> finalResult = new TreeMap<>();
        for (String key : economicalBowlerResult.keySet()){
            int runs = economicalBowlerResult.get(key)[0];
            int legal = economicalBowlerResult.get(key)[1];
            if (legal >= 6) {
                double result = Math.round((runs * 6.0) / legal);
                finalResult.put(key, result);
            }

        }
        Map<String, Double> top10Economical = finalResult.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue()
                        .thenComparing(Map.Entry::getKey))
                .limit(10)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldVal, newVal) -> oldVal,
                        LinkedHashMap::new
                ));

        return top10Economical;
    }
    public int  calculateTotalNumberOfMatchesDrawn(){
        int count = 0;
        try {
            ArrayList<ArrayList<String>> values = readCSVFile(matches);
            for (ArrayList<String> matches : values){
                    if (matches.get(8).equals("tie")){
                        count += 1;
                    }
            }

        } catch (IOException io) {
            System.out.println(io.getMessage());
        }
        return count;
    }
}
