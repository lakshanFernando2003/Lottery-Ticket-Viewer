package com.lottery.repository;

import com.lottery.model.LotteryDrawResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LotteryResultRepository extends JpaRepository<LotteryDrawResult, Integer> {

}

