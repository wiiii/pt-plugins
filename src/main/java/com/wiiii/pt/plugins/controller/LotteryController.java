package com.wiiii.pt.plugins.controller;

import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.service.lucky.LotteryService;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Range;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/v1/lucky")
@Validated
public class LotteryController {

    private final LotteryService lotteryService;

    @Autowired
    public LotteryController(LotteryService lotteryService) {
        this.lotteryService = lotteryService;
    }

    @GetMapping("/luckyDraw")
    public ResultVO<Object> draw(@Range(min = 1, max = 10, message = "不要随意改变抽奖次数!参数不合法!") @RequestParam Integer size) {
        log.info("开始抽奖");
        return lotteryService.handleDraw(size);
    }

    /**
     * 获取抽奖基本信息
     *
     * @return
     */
    @GetMapping("/getLotteryBasicInfo")
    public ResultVO<Object> getLotteryBasicInfo() {
        return lotteryService.getLotteryBasicInfo();
    }

}
