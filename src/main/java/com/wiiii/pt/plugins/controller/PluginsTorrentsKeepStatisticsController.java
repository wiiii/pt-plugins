package com.wiiii.pt.plugins.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.nexus.PluginsTorrentsKeepStatistics;
import com.wiiii.pt.plugins.service.nexus.IPluginsTorrentsKeepStatisticsService;
import com.wiiii.pt.plugins.utils.DateUtil;
import com.wiiii.pt.plugins.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 * 用户种子保种统计表 前端控制器
 * </p>
 *
 * @author wiiii
 * @since 2025-08-24
 */
@RestController
@RequestMapping("/v1/nexus/pluginsTorrentsKeepStatistics")
@RequiredArgsConstructor
public class PluginsTorrentsKeepStatisticsController {

    private final IPluginsTorrentsKeepStatisticsService iPluginsTorrentsKeepStatisticsService;

    @RequestMapping("/list")
    public ResultVO<List<PluginsTorrentsKeepStatistics>> list() {
        Users users = UserContext.get();
        Long id = users.getId();
        LambdaQueryWrapper<PluginsTorrentsKeepStatistics> queryWrapper = new LambdaQueryWrapper<>();
        String date = DateUtil.formatDate(LocalDate.now());
        queryWrapper.ge(PluginsTorrentsKeepStatistics::getKeepDate, date)
                .eq(PluginsTorrentsKeepStatistics::getUserId, id)
                .eq(PluginsTorrentsKeepStatistics::getKeepType, "01")
                .orderByDesc(PluginsTorrentsKeepStatistics::getCreateTime);
        List<PluginsTorrentsKeepStatistics> list = iPluginsTorrentsKeepStatisticsService.list(queryWrapper);
        if (!CollectionUtils.isEmpty(list)) {
            return ResultVO.success(list);
        }
        return ResultVO.success();
    }


}
