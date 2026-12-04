package campuslostfound;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        ReportManager reportManager = new ReportManager();
        MatchEngine matchEngine = new MatchEngine(reportManager);
        Scanner scanner = new Scanner(System.in);

        new CampusLostFoundConsole(reportManager, matchEngine, scanner).run();
    }
}