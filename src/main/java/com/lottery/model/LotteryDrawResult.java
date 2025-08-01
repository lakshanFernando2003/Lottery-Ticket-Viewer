package com.lottery.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Lottery_Draw_results")
public class LotteryDrawResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "day_of_week")
    private String dayOfWeek;

    @Column(name = "draw_date")
    private java.sql.Date drawDate;

    @Column(name = "lottery_name")
    private String lotteryName;

    @Column(name = "draw_number")
    private String drawNumber;

    @Column(name = "english_letter")
    private String englishLetter;

    @Column(name = "main_numbers", columnDefinition = "TEXT")
    private String mainNumbers;

    @Column(name = "special_numbers", columnDefinition = "TEXT")
    private String specialNumbers;

    // Constructors
    public LotteryDrawResult() {}

    public LotteryDrawResult(String dayOfWeek, java.sql.Date drawDate, String lotteryName,
                             String drawNumber, String englishLetter, String mainNumbers,
                             String specialNumbers) {
        this.dayOfWeek = dayOfWeek;
        this.drawDate = drawDate;
        this.lotteryName = lotteryName;
        this.drawNumber = drawNumber;
        this.englishLetter = englishLetter;
        this.mainNumbers = mainNumbers;
        this.specialNumbers = specialNumbers;
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public java.sql.Date getDrawDate() {
        return drawDate;
    }

    public void setDrawDate(java.sql.Date drawDate) {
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

    public String getEnglishLetter() {
        return englishLetter;
    }

    public void setEnglishLetter(String englishLetter) {
        this.englishLetter = englishLetter;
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
}
