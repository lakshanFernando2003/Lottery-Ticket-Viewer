package com.lottery.scraper;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.util.ArrayList;
import java.util.List;

public class LotteryScraper {
    public static List<ResultDisplayer> getLotteryResults() {
        List<ResultDisplayer> lotteryResults = new ArrayList<>();
        WebDriver driver = null;

        try {
            // Setup ChromeDriver
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--headless");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            driver = new ChromeDriver(options);

            // Navigate to the website
            driver.get("https://www.nlb.lk/lottery/jayoda");

            // Wait for the content to load
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("table.tbl")));

            // Get the draw date
            String drawDate = "Date not found";
            try {
                WebElement dateElement = driver.findElement(By.cssSelector("div.hdash h2"));
                drawDate = dateElement.getText();
            } catch (Exception e) {
                System.out.println("Could not find date element, using default");
            }

            // Get all lottery rows from the table
            List<WebElement> rows = driver.findElements(By.cssSelector("table.tbl tbody tr"));
//            System.out.println("Found " + rows.size() + " lottery result rows");

            for (WebElement row : rows) {
                try {
                    // Extract lottery name and draw number from first cell
                    WebElement firstCell = row.findElement(By.cssSelector("td:first-child"));
                    String cellText = firstCell.getText();

                    String lotteryName = "";
                    String drawNumber = "";

                    try {
                        WebElement strongElement = firstCell.findElement(By.tagName("strong"));
                        lotteryName = strongElement.getText();
                        // Extract draw number (the part after the lottery name)
                        String[] parts = cellText.split("\n");
                        if (parts.length > 1) {
                            drawNumber = parts[1].trim();
                        }
                    } catch (Exception e) {
                        // If no strong element, use the entire text
                        String[] parts = cellText.split("\n");
                        if (parts.length > 0) {
                            lotteryName = parts[0];
                            if (parts.length > 1) {
                                drawNumber = parts[1];
                            }
                        }
                    }

                    // Skip if we couldn't extract lottery name
                    if (lotteryName.isEmpty()) {
                        continue;
                    }

                    // Extract main numbers from the second cell
                    StringBuilder mainNumbers = new StringBuilder();
                    try {
                        WebElement secondCell = row.findElement(By.cssSelector("td:nth-child(2)"));
                        List<WebElement> numberElements = secondCell.findElements(By.cssSelector("ol.B li"));

                        for (WebElement numberElement : numberElements) {
                            String numberText = numberElement.getText().trim();
                            if (!numberText.isEmpty()) {
                                if (mainNumbers.length() > 0) {
                                    mainNumbers.append(" ");
                                }
                                mainNumbers.append(numberText);
                            }
                        }
                    } catch (Exception e) {
                        mainNumbers.append("Numbers not found");
                    }

                    // Extract special numbers (like Lakshapathi Double Chance, Dhanayogaya, etc.)
                    StringBuilder specialNumbers = new StringBuilder();
                    try {
                        WebElement secondCell = row.findElement(By.cssSelector("td:nth-child(2)"));
                        List<WebElement> spanElements = secondCell.findElements(By.tagName("span"));

                        for (WebElement span : spanElements) {
                            String spanText = span.getText().trim();
                            if (!spanText.isEmpty()) {
                                if (specialNumbers.length() > 0) {
                                    specialNumbers.append(" | ");
                                }
                                specialNumbers.append(spanText).append(": ");

                                // Get the numbers following this span
                                try {
                                    WebElement nextOl = span.findElement(By.xpath("following-sibling::ol[1]"));
                                    List<WebElement> specialNums = nextOl.findElements(By.tagName("li"));
                                    StringBuilder nums = new StringBuilder();
                                    for (WebElement num : specialNums) {
                                        String numText = num.getText().trim();
                                        if (!numText.isEmpty()) {
                                            if (nums.length() > 0) {
                                                nums.append(" ");
                                            }
                                            nums.append(numText);
                                        }
                                    }
                                    specialNumbers.append(nums.toString());
                                } catch (Exception e) {
                                    specialNumbers.append("N/A");
                                }
                            }
                        }
                    } catch (Exception e) {
                        // No special numbers found, which is fine for some lotteries
                    }

                    // Create and add the result
                    ResultDisplayer result = new ResultDisplayer(
                            drawDate,
                            lotteryName,
                            drawNumber,
                            mainNumbers.toString(),
                            specialNumbers.toString()
                    );

                    lotteryResults.add(result);
//                    System.out.println("Successfully extracted: " + lotteryName + " - " + drawNumber);

                } catch (Exception e) {
                    System.err.println("Error processing lottery row: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            System.err.println("Error accessing website: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }

        // If no results found, add a default message
        if (lotteryResults.isEmpty()) {
            lotteryResults.add(new ResultDisplayer(
                    "No date available",
                    "No lottery results found",
                    "N/A",
                    "Could not extract lottery data",
                    ""
            ));
        }

        return lotteryResults;
    }
}
