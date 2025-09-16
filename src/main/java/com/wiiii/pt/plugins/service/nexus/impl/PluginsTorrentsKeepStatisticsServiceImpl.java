package com.wiiii.pt.plugins.service.nexus.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wiiii.pt.plugins.entity.nexus.PluginsTorrentsKeepStatistics;
import com.wiiii.pt.plugins.mapper.PluginsTorrentsKeepStatisticsMapper;
import com.wiiii.pt.plugins.service.nexus.IPluginsTorrentsKeepStatisticsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * <p>
 * 用户种子保种统计表 服务实现类
 * </p>
 *
 * @author wiiii
 * @since 2025-08-24
 */
@Slf4j
@Service
public class PluginsTorrentsKeepStatisticsServiceImpl extends ServiceImpl<PluginsTorrentsKeepStatisticsMapper, PluginsTorrentsKeepStatistics> implements IPluginsTorrentsKeepStatisticsService {

    @Override
    public void calculateKeepTorrentsStatistics() {
        log.info("开始计算用户保种统计数据,{}", LocalDateTime.now());
        LambdaQueryWrapper<PluginsTorrentsKeepStatistics> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        String nowDateStr = DateUtil.getNowDateStr();
        lambdaQueryWrapper.eq(PluginsTorrentsKeepStatistics::getKeepType, "01")
                .eq(PluginsTorrentsKeepStatistics::getKeepDate, nowDateStr);
        int delete = this.baseMapper.delete(lambdaQueryWrapper);
        log.info("删除今日数据成功，数量为{}", delete);
        Long count = this.baseMapper.calculateKeepTorrentsStatistics(nowDateStr);
        log.info("计算用户保种统计数据成功,{}, {}", count, nowDateStr);
    }
}
