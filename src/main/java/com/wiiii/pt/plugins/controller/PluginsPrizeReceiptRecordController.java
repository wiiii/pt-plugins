package com.wiiii.pt.plugins.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.lucky.PluginsPrizeReceiptRecord;
import com.wiiii.pt.plugins.entity.lucky.vo.PluginsLuckyDrawRecordVo;
import com.wiiii.pt.plugins.entity.nexus.vo.PluginsPrizeReceiptRecordVo;
import com.wiiii.pt.plugins.service.lucky.IPluginsLuckyPrizeConfigService;
import com.wiiii.pt.plugins.service.lucky.IPluginsPrizeReceiptRecordService;
import com.wiiii.pt.plugins.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 奖品领取记录表 前端控制器
 * </p>
 *
 * @author wiiii
 * @since 2025-07-02
 */
@RestController
@RequestMapping("/v1/lucky/pluginsPrizeReceiptRecord")
public class PluginsPrizeReceiptRecordController {

    @Autowired
    private IPluginsPrizeReceiptRecordService iPluginsPrizeReceiptRecordService;

    @RequestMapping("/getRecordsByPage")
    public ResultVO<IPage<PluginsPrizeReceiptRecordVo>> list(@RequestBody PageReq<PluginsPrizeReceiptRecordVo> pageReq) {
        return iPluginsPrizeReceiptRecordService.getRecordsByPage(pageReq);
    }

    @RequestMapping("/add")
    public ResultVO<String> add(@RequestBody PluginsPrizeReceiptRecord pluginsPrizeReceiptRecord) {
        return iPluginsPrizeReceiptRecordService.add(pluginsPrizeReceiptRecord);

    }

    @RequestMapping("/getReward")
    public ResultVO<String> getReward() {
        return iPluginsPrizeReceiptRecordService.getReward();
    }

    /**
     * @description: 参与抽奖
     * @author wiiii
     * @date 2025/7/3 15:04
     * @version 1.0
     */
    @RequestMapping("/join")
    public ResultVO<String> join() {
        return iPluginsPrizeReceiptRecordService.join();
    }


    @RequestMapping("/getCountJoin")
    public ResultVO<Integer> getCountJoin() {
        return iPluginsPrizeReceiptRecordService.getCountJoin();
    }

    @RequestMapping("/detail")
    public String detail() {
        return "pluginsPrizeReceiptRecord/detail";
    }

}
