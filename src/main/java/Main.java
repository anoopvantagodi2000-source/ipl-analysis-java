import analysis.Analysis;
import printer.Printer;

public class Main {
    static void main(String[] args) {
        Analysis analysis = new Analysis();
        System.out.println("Matches played per season");
        Printer.print(analysis.findMatchesPlayedPerSeason());

        System.out.println("Number Of matches won each year");
        Printer.print(analysis.findNumberOfMatchesWonByEachTeam());

        System.out.println("Extra run conceded by bowling team in year 2016");
        Printer.print(analysis.findExtraRunsConcededByBowlingTeam());

        System.out.println("Top 10 economical bowlers in 2015");
        System.out.println(analysis.findTopEconomicalBowlerInGivenYear());

        System.out.println("Number of matches which resulted into tie in entire seasons");
        System.out.println(analysis.calculateTotalNumberOfMatchesDrawn());
    }
}