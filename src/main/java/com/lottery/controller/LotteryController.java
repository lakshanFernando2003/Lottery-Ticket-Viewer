package com.lottery.controller;

import com.lottery.model.LotteryDrawResult;
import com.lottery.service.LotteryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lottery")
@CrossOrigin(origins = "*")  // For development - restrict in production
public class LotteryController {

    private final LotteryService lotteryService;

    @Autowired
    public LotteryController(LotteryService lotteryService) {
        this.lotteryService = lotteryService;
    }

    @GetMapping("/results")
    public ResponseEntity<List<LotteryDrawResult>> getAllResults() {
        List<LotteryDrawResult> results = lotteryService.getAllLotteryResults();
        return ResponseEntity.ok(results);
    }

    @PostMapping("/refresh")
    public ResponseEntity<String> refreshData() {
        try {
            lotteryService.fetchAndSaveLotteryResults();
            return ResponseEntity.ok("Lottery results refreshed successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error refreshing lottery results: " + e.getMessage());
        }
    }
}
