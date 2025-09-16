package com.wiiii.pt.plugins.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.lucky.vo.PluginsLuckyDrawRecordVo;
import com.wiiii.pt.plugins.service.lucky.IPluginsLuckyDrawRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 抽奖记录表 前端控制器
 * </p>
 *
 * @author wiiii
 * @since 2025-05-24
 */
@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/v1/lucky/luckyDrawRecord")
public class PluginsLuckyDrawRecordController {

    private final IPluginsLuckyDrawRecordService pluginsLuckyDrawRecordService;

    public PluginsLuckyDrawRecordController(IPluginsLuckyDrawRecordService pluginsLuckyDrawRecordService) {
        this.pluginsLuckyDrawRecordService = pluginsLuckyDrawRecordService;
    }


    @PostMapping("/getRecordsByPage")
    public ResultVO<IPage<PluginsLuckyDrawRecordVo>> getRecordsByPage(@RequestBody PageReq<PluginsLuckyDrawRecordVo> pageReq) {
        return pluginsLuckyDrawRecordService.getRecordsByPage(pageReq);
    }

}

