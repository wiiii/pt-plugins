package com.wiiii.pt.plugins.common.runner;

import com.wiiii.pt.plugins.service.bank.IBankInterestService;
import com.wiiii.pt.plugins.service.bank.IBankLoanInfoService;
import com.wiiii.pt.plugins.service.lucky.IPluginsPrizeReceiptRecordService;
import com.wiiii.pt.plugins.service.nexus.IPluginsTorrentsKeepRecordService;
import com.wiiii.pt.plugins.service.nexus.IPluginsTorrentsKeepStatisticsService;
import com.wiiii.pt.plugins.service.nexus.ITorrentsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * @author ClearRain
 * @version v1.0.0
 * @description: InterestRunner
 * @date 2025/3/7 14:13
 */
@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class InterestRunner {

    private final IBankInterestService bankInterestService;

    private final IBankLoanInfoService bankLoanInfoService;

    private final IPluginsPrizeReceiptRecordService pluginsPrizeReceiptRecordService;

    private final ITorrentsService iTorrentsService;

    private final IPluginsTorrentsKeepRecordService iPluginsTorrentsKeepRecordService;

    private final IPluginsTorrentsKeepStatisticsService iPluginsTorrentsKeepStatisticsService;

    /**
     * 日利息计算
     * 每天凌晨0点10分0秒执行
     */
    @Scheduled(cron = "0 30 1 * * ?")
    public void calculateUserInterest() {
        log.info("开始计算利息");
        bankInterestService.calculateUserInterest();
        log.info("结束计算利息");
    }

    /**
     * 月度利息入账
     * 每月1号凌晨0点30分执行
     */
    @Scheduled(cron = "0 30 0 1 * ?")
    public void settleMonthInterest() {
        log.info("开始月度利息入账");
        bankInterestService.settleMonthInterest();
        log.info("结束月度利息入账");
    }

    /**
     * 贷款利息计算
     * 每月1号凌晨0点30分执行
     */
    @Scheduled(cron = "0 40 0 * * ?")
    public void calculateLoanInterest() {
        log.info("开始结算贷款利息");
        bankLoanInfoService.calculateLoanInterest();
        log.info("结束结算贷款利息");
    }


    /**
     * 贷款利息计算
     * 每月1号凌晨0点30分执行
     */
    @Scheduled(cron = "0 30 23 * * ?")
    public void calculateEveryDayPrizeReceiptRecord() {
        log.info("开始抽取每天的奖品,{}", LocalDateTime.now());
        pluginsPrizeReceiptRecordService.calculateEveryDayPrizeReceiptRecord();
        log.info("结束抽取每天的奖品,{}", LocalDateTime.now());
    }

    /**
     * @description: 每天查询超过24小时未辅种的信息进行提醒.
     * @author wiiii
     * @date 2025/8/17 20:44
     * @version 1.0
     */
    @Scheduled(cron = "0 0 23 * * ?")
    public void calculateTorrentsMoreThan24HNotSeed() {
        log.info("开始查询超过24小时未辅种的信息进行提醒,{}", LocalDateTime.now());
        iTorrentsService.calculateTorrentsMoreThan24HNotSeed();
        log.info("结束查询超过24小时未辅种的信息进行提醒,{}", LocalDateTime.now());
    }


    /**
     * @description: 每天计算用户保种数据量, 统计三次.
     * @author wiiii
     * @date 2025/8/17 20:44
     * @version 1.0
     */
    @Scheduled(cron = "30 0 00,08,16 * * ?")
    public void calculateKeepTorrents() {
        log.info("开始计算用户保种,{}", LocalDateTime.now());
        iPluginsTorrentsKeepRecordService.calculateKeepTorrents();
        log.info("结束计算用户保种,{}", LocalDateTime.now());
        log.info("开始计算用户保种统计数据,{}", LocalDateTime.now());
        iPluginsTorrentsKeepStatisticsService.calculateKeepTorrentsStatistics();
        log.info("开始计算用户保种统计数据,{}", LocalDateTime.now());
    }


}
