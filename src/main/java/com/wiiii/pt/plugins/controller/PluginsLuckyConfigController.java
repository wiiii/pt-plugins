package com.wiiii.pt.plugins.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyConfig;
import com.wiiii.pt.plugins.service.lucky.IPluginsLuckyConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author wiiii
 * @since 2025-05-24
 */
@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/v1/lucky/pluginsLuckyConfig")
public class PluginsLuckyConfigController {

    @Autowired
    private IPluginsLuckyConfigService iPluginsLuckyConfigService;

    @RequestMapping("/list")
    public ResultVO<List<PluginsLuckyConfig>> list(@RequestBody PluginsLuckyConfig pluginsLuckyConfig) {
        LambdaQueryWrapper<PluginsLuckyConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(pluginsLuckyConfig.getName()), PluginsLuckyConfig::getName, pluginsLuckyConfig.getName())
                .eq(StringUtils.hasText(pluginsLuckyConfig.getType()), PluginsLuckyConfig::getType, pluginsLuckyConfig.getType())
                .eq(PluginsLuckyConfig::getIsDeleted, 0)
                .orderByAsc(PluginsLuckyConfig::getId);
        List<PluginsLuckyConfig> list = iPluginsLuckyConfigService.list(queryWrapper);
        return ResultVO.success(list);
    }


}
