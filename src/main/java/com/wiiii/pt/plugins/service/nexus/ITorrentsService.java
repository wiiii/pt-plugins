package com.wiiii.pt.plugins.service.nexus;

import com.wiiii.pt.plugins.entity.nexus.Torrents;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author wiiii
 * @since 2025-08-17
 */
public interface ITorrentsService extends IService<Torrents> {

    void calculateTorrentsMoreThan24HNotSeed();

}
