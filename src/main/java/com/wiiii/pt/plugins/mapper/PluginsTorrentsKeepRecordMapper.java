package com.wiiii.pt.plugins.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wiiii.pt.plugins.entity.nexus.PluginsTorrentsKeepRecord;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 用户种子保种记录表 Mapper 接口
 * </p>
 *
 * @author wiiii
 * @since 2025-08-24
 */
public interface PluginsTorrentsKeepRecordMapper extends BaseMapper<PluginsTorrentsKeepRecord> {

    Long insertKeepTorrents(@Param("nowDateStr") String nowDateStr);

}
