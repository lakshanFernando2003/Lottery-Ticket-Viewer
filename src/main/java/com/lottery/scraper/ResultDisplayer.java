package com.lottery.scraper;

public class ResultDisplayer {
    private String drawDate;
    private String lotteryName;
    private String drawNumber;
    private String mainNumbers;
    private String specialNumbers;

    // Constructor
    public ResultDisplayer(String drawDate, String lotteryName, String drawNumber, String mainNumbers, String specialNumbers) {
        this.drawDate = drawDate;
        this.lotteryName = lotteryName;
        this.drawNumber = drawNumber;
        this.mainNumbers = mainNumbers;
        this.specialNumbers = specialNumbers;
    }

    // Getters and Setters
    public String getDrawDate() {
        return drawDate;
    }

    public void setDrawDate(String drawDate) {
        this.drawDate = drawDate;
    }

    public String getLotteryName() {
        return lotteryName;
    }

    public void setLotteryName(String lotteryName) {
        this.lotteryName = lotteryName;
    }

    public String getDrawNumber() {
        return drawNumber;
    }

    public void setDrawNumber(String drawNumber) {
        this.drawNumber = drawNumber;
    }

    public String getMainNumbers() {
        return mainNumbers;
    }

    public void setMainNumbers(String mainNumbers) {
        this.mainNumbers = mainNumbers;
    }

    public String getSpecialNumbers() {
        return specialNumbers;
    }

    public void setSpecialNumbers(String specialNumbers) {
        this.specialNumbers = specialNumbers;
    }

    // Method to display the results in a formatted way
    public void displayResult() {
        System.out.println("Draw Date: " + drawDate);
        System.out.println("Lottery: " + lotteryName);
        System.out.println("Draw Number: " + drawNumber);
        System.out.println("Main Numbers: " + mainNumbers);
        if (specialNumbers != null && !specialNumbers.isEmpty()) {
            System.out.println("Special Numbers: " + specialNumbers);
        }
        System.out.println("------------------------");
    }

    // Override toString method for easy printing
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Draw Date: ").append(drawDate).append("\n");
        sb.append("Lottery: ").append(lotteryName).append("\n");
        sb.append("Draw Number: ").append(drawNumber).append("\n");
        sb.append("Main Numbers: ").append(mainNumbers).append("\n");
        if (specialNumbers != null && !specialNumbers.isEmpty()) {
            sb.append("Special Numbers: ").append(specialNumbers).append("\n");
        }
        return sb.toString();
    }
}
