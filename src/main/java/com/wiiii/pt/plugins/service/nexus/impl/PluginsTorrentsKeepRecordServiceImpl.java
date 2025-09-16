package com.wiiii.pt.plugins.service.nexus.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wiiii.pt.plugins.entity.nexus.PluginsTorrentsKeepRecord;
import com.wiiii.pt.plugins.mapper.PluginsTorrentsKeepRecordMapper;
import com.wiiii.pt.plugins.service.nexus.IPluginsTorrentsKeepRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.utils.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * <p>
 * 用户种子保种记录表 服务实现类
 * </p>
 *
 * @author wiiii
 * @since 2025-08-24
 */
@Slf4j
@Service
public class PluginsTorrentsKeepRecordServiceImpl extends ServiceImpl<PluginsTorrentsKeepRecordMapper, PluginsTorrentsKeepRecord> implements IPluginsTorrentsKeepRecordService {

    @Override
    public void calculateKeepTorrents() {
        String nowDateStr = DateUtil.getNowDateStr();
        LambdaQueryWrapper<PluginsTorrentsKeepRecord> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(PluginsTorrentsKeepRecord::getKeepDate, nowDateStr);
        int count = this.baseMapper.delete(lambdaQueryWrapper);
        log.info("用户保种信息删除成功，数量为{}", count);
        // 将保种信息插入到当前表
        Long l = this.baseMapper.insertKeepTorrents(nowDateStr);
        log.info("用户保种信息插入成功，数量为{}", l);
        // 获取前30天的日期
        LocalDate date = LocalDate.now().minusDays(30);
        // 判断该日期是否是月末
        boolean isLastDayOfMonth = date.equals(date.with(TemporalAdjusters.lastDayOfMonth()));
        if (!isLastDayOfMonth){
            String before30Day= DateUtil.formatDate(date);
            // 删除前30天数据
            LambdaQueryWrapper<PluginsTorrentsKeepRecord> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(PluginsTorrentsKeepRecord::getKeepDate, before30Day);
            int delete = this.baseMapper.delete(queryWrapper);
            log.info("删除前30天数据成功，数量为{}", delete);
        }else {
            // 月末数据不删除
            log.info("该日期:{}是月末，不删除数据",  date);
        }

    }
}
