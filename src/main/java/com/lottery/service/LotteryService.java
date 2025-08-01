package com.lottery.service;

import com.lottery.model.LotteryDrawResult;
import com.lottery.repository.LotteryResultRepository;
import com.lottery.scraper.LotteryScraper;
import com.lottery.scraper.ResultDisplayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class LotteryService {
    private static final Logger logger = LoggerFactory.getLogger(LotteryService.class);
    private final LotteryResultRepository lotteryResultRepository;

    @Autowired
    public LotteryService(LotteryResultRepository lotteryResultRepository) {
        this.lotteryResultRepository = lotteryResultRepository;
    }

    public void fetchAndSaveLotteryResults() {
        logger.info("Starting to fetch lottery results...");
        List<ResultDisplayer> scrapedResults = LotteryScraper.getLotteryResults();

        for (ResultDisplayer result : scrapedResults) {
            try {
                LotteryDrawResult drawResult = convertToDrawResult(result);
                if (drawResult != null) {
                    lotteryResultRepository.save(drawResult);
                    logger.info("Saved lottery result: {} - {}", drawResult.getLotteryName(), drawResult.getDrawNumber());
                }
            } catch (Exception e) {
                logger.error("Error saving lottery result: " + result.getLotteryName(), e);
            }
        }

        logger.info("Finished fetching and saving lottery results");
    }

    public List<LotteryDrawResult> getAllLotteryResults() {
        return lotteryResultRepository.findAll();
    }

    private LotteryDrawResult convertToDrawResult(ResultDisplayer result) {
        try {
            // Parse draw date from the string like "Thursday July 31, 2025"
            String drawDateStr = result.getDrawDate().trim();

            // Extract day of week
            String dayOfWeek = extractDayOfWeek(drawDateStr);

            // Extract and parse the actual date
            Date sqlDate = extractAndParseDate(drawDateStr);

            // Extract English letter if present in the draw number
            String drawNumber = result.getDrawNumber().trim();
            String englishLetter = "";

            // Check if draw number contains English letter (e.g., "1234A")
            Pattern pattern = Pattern.compile("[A-Za-z]");
            Matcher matcher = pattern.matcher(drawNumber);
            if (matcher.find()) {
                englishLetter = matcher.group();
                drawNumber = drawNumber.replace(englishLetter, "").trim();
            }
            // If no letter in draw number, check the main numbers
            else {
                String mainNumbers = result.getMainNumbers().trim();
                String[] parts = mainNumbers.split(" ");

                // Check if the first part is an English letter or word (all alphabetic)
                if (parts.length > 0 && parts[0].matches("[A-Za-z]+")) {
                    englishLetter = parts[0];

                    // Remove the letter from main numbers
                    StringBuilder newMainNumbers = new StringBuilder();
                    for (int i = 1; i < parts.length; i++) {
                        if (i > 1) newMainNumbers.append(" ");
                        newMainNumbers.append(parts[i]);
                    }
                    result.setMainNumbers(newMainNumbers.toString());
                }
            }

            return new LotteryDrawResult(
                dayOfWeek,
                sqlDate,
                result.getLotteryName(),
                drawNumber,
                englishLetter,
                result.getMainNumbers(),
                result.getSpecialNumbers()
            );

        } catch (Exception e) {
            logger.error("Error converting scraped result to database entity", e);
            // Create a default entry with current date when parsing fails
            return createDefaultDrawResult(result);
        }
    }

    private LotteryDrawResult createDefaultDrawResult(ResultDisplayer result) {
        // Create a fallback result when date parsing fails
        return new LotteryDrawResult(
            "Unknown",
            new java.sql.Date(System.currentTimeMillis()),
            result.getLotteryName(),
            result.getDrawNumber(),
            "",
            result.getMainNumbers(),
            result.getSpecialNumbers()
        );
    }

    private String extractDayOfWeek(String dateStr) {
        // Extract day of week from strings like "Thursday July 31, 2025" or "Wednesday, 10 July 2024"
        if (dateStr.contains(",")) {
            return dateStr.substring(0, dateStr.indexOf(",")).trim();
        } else if (dateStr.contains(" ")) {
            return dateStr.substring(0, dateStr.indexOf(" ")).trim();
        }
        return "";
    }

    private Date extractAndParseDate(String dateStr) throws ParseException {
        try {
            // First try the format with comma: "Wednesday, 10 July 2024"
            if (dateStr.contains(",")) {
                String dateWithoutDay = dateStr.substring(dateStr.indexOf(",") + 1).trim();
                SimpleDateFormat inputFormat = new SimpleDateFormat("dd MMMM yyyy");
                java.util.Date parsedDate = inputFormat.parse(dateWithoutDay);
                return new Date(parsedDate.getTime());
            }
            // Try the format without comma: "Thursday July 31"
            else {
                String[] parts = dateStr.split(" ");
                if (parts.length >= 3) {
                    // Format: [DayOfWeek] [Month] [Day]
                    String month = parts[1];     // e.g., "July"
                    String day = parts[2].replace(",", ""); // Fix: replace comma with empty string, not space

                    // Use current year if not provided
                    int year = java.time.Year.now().getValue();
                    if (parts.length > 3 && parts[3].matches("\\d{4}")) {
                        year = Integer.parseInt(parts[3]);
                    }

                    // Create a standardized date string
                    String formattedDate = day + " " + month + " " + year;

                    SimpleDateFormat inputFormat = new SimpleDateFormat("dd MMMM yyyy");
                    java.util.Date parsedDate = inputFormat.parse(formattedDate);
                    return new Date(parsedDate.getTime());
                }
            }

            // Fallback to current date if format doesn't match
            logger.warn("Unable to parse date: {}, using current date", dateStr);
            return new Date(System.currentTimeMillis());
        } catch (Exception e) {
            logger.warn("Error parsing date: {}, using current date", dateStr);
            return new Date(System.currentTimeMillis());
        }
    }
}
