import analysis.Analysis;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnalysisTest {
    @TempDir
    Path tempDir;
    Analysis analysis;
    @BeforeEach
    void setUp() throws IOException{
        Path matches = tempDir.resolve("matches.csv");
        Path deliveries = tempDir.resolve("deliveries.csv");
        String matchesData = """
                id,season,city,date,team1,team2,toss_winner,toss_decision,result,dl_applied,winner,win_by_runs,win_by_wickets,player_of_match,venue,umpire1,umpire2,umpire3
                1,2015,Mumbai,2015-04-08,MI,KKR,MI,field,normal,0,MI,0,7,RG Sharma,Wankhede Stadium,HDPK Dharmasena,RK Illingworth,
                2,2015,Chennai,2015-04-09,CSK,DC,CSK,bat,normal,0,CSK,1,0,A Nehra,MA Chidambaram Stadium,CB Gaffaney,K Srinath,
                3,2015,Bangalore,2015-04-10,RCB,SRH,SRH,field,tie,0,,0,0,DA Warner,M Chinnaswamy Stadium,AK Chaudhary,VA Kulkarni,
                4,2016,Mumbai,2016-04-09,MI,KKR,KKR,field,normal,0,KKR,0,6,AD Russell,Wankhede Stadium,Nitin Menon,S Ravi,
                5,2016,Delhi,2016-04-10,DD,RCB,DD,bat,normal,0,DD,15,0,SV Samson,Feroz Shah Kotla,CK Nandan,M Erasmus,
                6,2017,Hyderabad,2017-04-05,SRH,RCB,SRH,field,normal,0,SRH,35,0,Yuvraj Singh,Rajiv Gandhi International Stadium,AY Dandekar,NJ Llong,
                """;
        String deliveriesData = """
                match_id,inning,batting_team,bowling_team,over,ball,batsman,non_striker,bowler,is_super_over,wide_runs,bye_runs,legbye_runs,noball_runs,penalty_runs,batsman_runs,extra_runs,total_runs,player_dismissed,dismissal_kind,fielder
                4,1,Mumbai Indians,Sunrisers Hyderabad,1,1,RG Sharma,PA Patel,B Kumar,0,0,0,0,0,0,4,0,4,,,
                4,1,Mumbai Indians,Sunrisers Hyderabad,1,2,PA Patel,RG Sharma,B Kumar,0,1,0,0,0,0,0,1,1,,,
                4,1,Mumbai Indians,Sunrisers Hyderabad,1,3,RG Sharma,PA Patel,B Kumar,0,0,0,1,0,0,0,1,1,,,
                5,1,Royal Challengers Bangalore,Delhi Daredevils,2,1,AB de Villiers,V Kohli,A Mishra,0,0,0,0,0,0,2,0,2,,,
                5,1,Royal Challengers Bangalore,Delhi Daredevils,2,2,V Kohli,AB de Villiers,A Mishra,0,0,0,0,1,0,1,1,2,,,
                5,1,Royal Challengers Bangalore,Delhi Daredevils,2,3,AB de Villiers,V Kohli,A Mishra,0,0,0,0,0,0,6,0,6,,,
                """;
        Files.writeString(matches,matchesData);
        Files.writeString(deliveries,deliveriesData);
        this.analysis = new Analysis(matches,deliveries);
    }
    @Test
    public void testMatchesPlayedPerSeason(){
        TreeMap<String,Integer> exceptedResult = new TreeMap<>();
        exceptedResult.put("2015",3);
        exceptedResult.put("2016",2);
        exceptedResult.put("2017",1);
        TreeMap<String, Integer> actual =
                analysis.findMatchesPlayedPerSeason();
        assertEquals(exceptedResult,actual);
    }
    @Test
    public void testFindNumberOfMatchesWonByEachTeam(){
        TreeMap<String,Integer> exceptedResult = new TreeMap<>();
//        {
//            "CSK" = 1,
//                    "DD"  = 1,
//                    "KKR" = 1,
//                    "MI"  = 1,
//                    "SRH" = 1
//        }
        exceptedResult.put("CSK", 1);
        exceptedResult.put("DD", 1);
        exceptedResult.put("KKR", 1);
        exceptedResult.put("MI",1);
        exceptedResult.put("SRH",1);

        TreeMap<String,Integer> actualResult = analysis.findNumberOfMatchesWonByEachTeam();
        Assertions.assertEquals(exceptedResult,actualResult);
    }
    @Test
    public void testFindExtraRunsConcededByBowlingTeam(){
        TreeMap<String,Integer> exceptedResult = new TreeMap<>();
//        {
//            "Sunrisers Hyderabad" = 2,
//                    "Delhi Daredevils" = 1
//        }
        exceptedResult.put("Sunrisers Hyderabad",2);
        exceptedResult.put("Delhi Daredevils",1);

        TreeMap<String,Integer> actualResult = analysis.findExtraRunsConcededByBowlingTeam();
        Assertions.assertEquals(exceptedResult,actualResult);


    }
    @Test
    void shouldReturnZeroWhenNoMatchesAreTied() throws IOException {

        String data = """
            id,season,city,date,team1,team2,toss_winner,toss_decision,result,dl_applied,winner,win_by_runs,win_by_wickets,player_of_match,venue,umpire1,umpire2,umpire3
            1,2015,Mumbai,2015-04-08,MI,KKR,MI,field,normal,0,MI,0,7,RG Sharma,Wankhede Stadium,U1,U2,
            2,2015,Chennai,2015-04-09,CSK,DC,CSK,bat,normal,0,CSK,1,0,A Nehra,MA Chidambaram Stadium,U1,U2,
            """;

        Files.writeString(tempDir.resolve("matches.csv"), data);

        assertEquals(0, analysis.calculateTotalNumberOfMatchesDrawn());
    }
    @Test
    void shouldCountAllMatchesWhenEveryMatchIsTied() throws IOException {

        String data = """
            id,season,city,date,team1,team2,toss_winner,toss_decision,result,dl_applied,winner,win_by_runs,win_by_wickets,player_of_match,venue,umpire1,umpire2,umpire3
            1,2015,Mumbai,2015-04-08,MI,KKR,MI,field,tie,0,,0,0,Player1,Wankhede Stadium,U1,U2,
            2,2015,Chennai,2015-04-09,CSK,DC,CSK,bat,tie,0,,0,0,Player2,MA Chidambaram Stadium,U1,U2,
            """;

        Files.writeString(tempDir.resolve("matches.csv"), data);

        assertEquals(2, analysis.calculateTotalNumberOfMatchesDrawn());
    }
    @Test
    void shouldReturnZeroWhenMatchesFileIsEmpty() throws IOException {

        String data = """
            id,season,city,date,team1,team2,toss_winner,toss_decision,result,dl_applied,winner,win_by_runs,win_by_wickets,player_of_match,venue,umpire1,umpire2,umpire3
            """;

        Files.writeString(tempDir.resolve("matches.csv"), data);

        assertEquals(0, analysis.calculateTotalNumberOfMatchesDrawn());
    }
    @Test
    void shouldReturnEmptyMapWhenNoDeliveriesExistFor2016() throws IOException {

        Files.writeString(tempDir.resolve("deliveries.csv"), """
            match_id,inning,batting_team,bowling_team,over,ball,batsman,non_striker,bowler,is_super_over,wide_runs,bye_runs,legbye_runs,noball_runs,penalty_runs,batsman_runs,extra_runs,total_runs,player_dismissed,dismissal_kind,fielder
            """);

        assertTrue(analysis.findExtraRunsConcededByBowlingTeam().isEmpty());
    }
    @Test
    void shouldIgnoreMatchesWithoutWinner() throws IOException {

        String data = """
            id,season,city,date,team1,team2,toss_winner,toss_decision,result,dl_applied,winner,win_by_runs,win_by_wickets,player_of_match,venue,umpire1,umpire2,umpire3
            1,2015,Mumbai,2015-04-08,MI,KKR,MI,field,tie,0,,0,0,Player1,Wankhede Stadium,U1,U2,
            """;

        Files.writeString(tempDir.resolve("matches.csv"), data);

        assertTrue(analysis.findNumberOfMatchesWonByEachTeam().isEmpty());
    }

}
