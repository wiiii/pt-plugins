package com.wiiii.pt.plugins.service.nexus;

import com.wiiii.pt.plugins.entity.nexus.PluginsTorrentsKeepRecord;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 用户种子保种记录表 服务类
 * </p>
 *
 * @author wiiii
 * @since 2025-08-24
 */
public interface IPluginsTorrentsKeepRecordService extends IService<PluginsTorrentsKeepRecord> {

    void calculateKeepTorrents();


}
