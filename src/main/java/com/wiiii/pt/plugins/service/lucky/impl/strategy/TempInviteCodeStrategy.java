package com.wiiii.pt.plugins.service.lucky.impl.strategy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wiiii.pt.plugins.common.constant.ConstantUtils;
import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.lucky.Invites;
import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyConfig;
import com.wiiii.pt.plugins.mapper.InvitesMapper;
import com.wiiii.pt.plugins.mapper.PluginsLuckyConfigMapper;
import com.wiiii.pt.plugins.service.lucky.DrawStrategy;
import com.wiiii.pt.plugins.utils.UuidUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class TempInviteCodeStrategy implements DrawStrategy {

    private final InvitesMapper invitesMapper;

    private final PluginsLuckyConfigMapper pluginsLuckyConfigMapper;

    @Override
    public PrizeTypeEnum getType() {
        return PrizeTypeEnum.TEMP_INVITE_CODE;
    }

    @Override
    public void draw(Users user, Long value) {
        log.info("用户{}抽奖，获得临时邀请码{}张", user.getId(), value);
        LambdaQueryWrapper<PluginsLuckyConfig> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(PluginsLuckyConfig::getType, ConstantUtils.LUCKY_DRAW_CONFIG)
                .eq(PluginsLuckyConfig::getName, ConstantUtils.TEMP_CODE_EXPIRE_DAY);
        PluginsLuckyConfig pluginsLuckyConfig = pluginsLuckyConfigMapper.selectOne(lambdaQueryWrapper);
        String expireDay = "7";
        if (pluginsLuckyConfig != null) {
            log.info("临时邀请码有效期：{}", pluginsLuckyConfig.getValue());
            expireDay = pluginsLuckyConfig.getValue();
        }

        // 更新补签卡数量
        for (int i = 0; i < value; i++){
            Invites invites = new Invites();
            invites.setInviter(user.getId());
            invites.setHash(UuidUtil.generateUuidWithoutHyphen());
            // 邀请码七天有效哦
            LocalDateTime now = LocalDateTime.now();
            invites.setCreatedAt(now);
            invites.setExpiredAt(now.plusDays(Long.parseLong(expireDay)));
            invites.setValid(0);
            invitesMapper.insert(invites);
        }
        log.info("用户{}抽奖，获得临时邀请码{}张成功", user.getUsername(), value);
    }


}
