package com.wiiii.pt.plugins.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wiiii.pt.plugins.entity.nexus.PluginsTorrentsKeepStatistics;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 用户种子保种统计表 Mapper 接口
 * </p>
 *
 * @author wiiii
 * @since 2025-08-24
 */
public interface PluginsTorrentsKeepStatisticsMapper extends BaseMapper<PluginsTorrentsKeepStatistics> {

    Long calculateKeepTorrentsStatistics(@Param("nowDateStr") String nowDateStr);


}
