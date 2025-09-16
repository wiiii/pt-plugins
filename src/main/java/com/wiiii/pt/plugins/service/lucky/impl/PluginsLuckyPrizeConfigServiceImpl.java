package com.wiiii.pt.plugins.service.lucky.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.common.constant.ConstantUtils;
import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyPrizeConfig;
import com.wiiii.pt.plugins.mapper.PluginsLuckyPrizeConfigMapper;
import com.wiiii.pt.plugins.service.lucky.IPluginsLuckyPrizeConfigService;
import com.wiiii.pt.plugins.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author wiiii
 * @since 2025-05-24
 */
@Slf4j
@Service
public class PluginsLuckyPrizeConfigServiceImpl extends ServiceImpl<PluginsLuckyPrizeConfigMapper, PluginsLuckyPrizeConfig> implements IPluginsLuckyPrizeConfigService {

    private final RedisUtil redisUtil;

    public PluginsLuckyPrizeConfigServiceImpl(RedisUtil redisUtil) {
        this.redisUtil = redisUtil;
    }

    @Override
    public List<PluginsLuckyPrizeConfig> listInfo() {
        List<PluginsLuckyPrizeConfig> list = null;
        String str = (String) redisUtil.get(ConstantUtils.PLUGINS_LUCKY_PRIZE_CONFIG);
        if (StringUtils.hasText(str)) {
            // 从缓存中取
            log.info("从缓存中获取,银行抽奖信息!");
            list = JSONUtil.toList(str, PluginsLuckyPrizeConfig.class);
        } else {
            LambdaQueryWrapper<PluginsLuckyPrizeConfig> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper
                    .eq(PluginsLuckyPrizeConfig::getIsDeleted, 0)
                    .orderByAsc(PluginsLuckyPrizeConfig::getId);
            list = this.list(lambdaQueryWrapper);
            redisUtil.setExpireAtMidnight(ConstantUtils.PLUGINS_LUCKY_PRIZE_CONFIG, JSONUtil.toJsonStr(list));
        }
        return list;
    }
}
