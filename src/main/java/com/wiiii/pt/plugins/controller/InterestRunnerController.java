package com.wiiii.pt.plugins.controller;


import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.runner.InterestRunner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@Slf4j
@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/interestRunner")
public class InterestRunnerController {

    private final InterestRunner interestRunner;

    //
    // @RequestMapping("calculateLoanInterest")
    // public ResultVO<String> calculateLoanInterest() {
    //     interestRunner.calculateLoanInterest();
    //     return ResultVO.success("计算成功");
    // }
    //
    //
    // @RequestMapping("calculateUserInterest")
    // public ResultVO<String> calculateUserInterest() {
    //     interestRunner.calculateUserInterest();
    //     return ResultVO.success("计算成功");
    // }
    //
    // @RequestMapping("settleMonthInterest")
    // public ResultVO<String> settleMonthInterest() {
    //     interestRunner.settleMonthInterest();
    //     return ResultVO.success("结算成功");
    // }
    //
    // @RequestMapping("calculateEveryDayPrizeReceiptRecord")
    // public ResultVO<String> calculateEveryDayPrizeReceiptRecord() {
    //     interestRunner.calculateEveryDayPrizeReceiptRecord();
    //     return ResultVO.success("结算成功");
    // }

    @RequestMapping("calculateKeepTorrents")
    public ResultVO<String> calculateKeepTorrents() {
        interestRunner.calculateKeepTorrents();
        return ResultVO.success("结算成功");
    }

}
