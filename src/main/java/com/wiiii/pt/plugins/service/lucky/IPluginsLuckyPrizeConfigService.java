package com.wiiii.pt.plugins.service.lucky;

import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyPrizeConfig;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author wiiii
 * @since 2025-05-24
 */
public interface IPluginsLuckyPrizeConfigService extends IService<PluginsLuckyPrizeConfig> {

    List<PluginsLuckyPrizeConfig> listInfo();


}
