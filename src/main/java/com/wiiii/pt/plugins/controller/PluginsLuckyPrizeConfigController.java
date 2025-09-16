package com.wiiii.pt.plugins.controller;

import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyPrizeConfig;
import com.wiiii.pt.plugins.service.lucky.IPluginsLuckyPrizeConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author wiiii
 * @since 2025-05-24
 */
@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/v1/lucky/luckyPrizeConfig")
public class PluginsLuckyPrizeConfigController {

    private final IPluginsLuckyPrizeConfigService iPluginsLuckyPrizeConfigService;

    public PluginsLuckyPrizeConfigController(IPluginsLuckyPrizeConfigService iPluginsLuckyPrizeConfigService) {
        this.iPluginsLuckyPrizeConfigService = iPluginsLuckyPrizeConfigService;
    }

    @RequestMapping("/list")
    public ResultVO<List<PluginsLuckyPrizeConfig>> list() {
        List<PluginsLuckyPrizeConfig> list = iPluginsLuckyPrizeConfigService.listInfo();
        return ResultVO.success(list);
    }

}
