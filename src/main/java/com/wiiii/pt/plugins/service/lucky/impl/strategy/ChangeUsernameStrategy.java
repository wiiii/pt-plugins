package com.wiiii.pt.plugins.service.lucky.impl.strategy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wiiii.pt.plugins.common.constant.ConstantUtils;
import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.lucky.UserMetas;
import com.wiiii.pt.plugins.mapper.UserMetasMapper;
import com.wiiii.pt.plugins.service.lucky.DrawStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChangeUsernameStrategy implements DrawStrategy {

    private final UserMetasMapper userMetasMapper;

    private final MagicValueStrategy magicValueStrategy;

    @Override
    public PrizeTypeEnum getType() {
        return PrizeTypeEnum.CHANGE_USERNAME_CARD;
    }

    @Override
    public void draw(Users users, Long value) {
        log.info("用户{}抽奖，获得改名卡{}", users.getId(), value);
        LambdaQueryWrapper<UserMetas> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserMetas::getUid, users.getId());
        queryWrapper.eq(UserMetas::getMetaKey, ConstantUtils.CHANGE_USERNAME);
        UserMetas userMetas = userMetasMapper.selectOne(queryWrapper);
        if (userMetas == null){
            //新增 user_metas
            userMetas = new UserMetas();
            userMetas.setUid(users.getId());
            userMetas.setMetaKey(ConstantUtils.CHANGE_USERNAME);
            userMetas.setStatus(0);
            userMetasMapper.insert(userMetas);
        } else {
            log.info("用户{}已拥有改名卡,新增魔力：18888", users.getId());
            magicValueStrategy.draw(users, 18888L);
        }
    }
}
