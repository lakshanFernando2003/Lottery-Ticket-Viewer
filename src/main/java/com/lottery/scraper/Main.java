package com.lottery.scraper;

import java.util.List;

public class Main {
    public static void main(String[] args){
        System.out.println("Starting Lottery Results Scraper...");
        System.out.println("This may take a moment to download ChromeDriver and load the webpage...");

        // Fetch Lottery Results from scraper
        List<ResultDisplayer> results = LotteryScraper.getLotteryResults();

        System.out.println("=== LOTTERY RESULTS ===");
        System.out.println("Found " + results.size() + " lottery results:");
        System.out.println();

        // Display the results
        for (ResultDisplayer result : results) {
            System.out.println(result);
            System.out.println("------------------------");
        }

        System.out.println("=== END OF RESULTS ===");
    }
}
