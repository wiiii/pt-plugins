package com.wiiii.pt.plugins.service.nexus;

import com.wiiii.pt.plugins.entity.nexus.PluginsTorrentsKeepStatistics;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 用户种子保种统计表 服务类
 * </p>
 *
 * @author wiiii
 * @since 2025-08-24
 */
public interface IPluginsTorrentsKeepStatisticsService extends IService<PluginsTorrentsKeepStatistics> {

    void calculateKeepTorrentsStatistics();
    
}
