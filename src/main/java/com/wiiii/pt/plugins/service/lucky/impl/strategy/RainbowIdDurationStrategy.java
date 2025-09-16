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

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class RainbowIdDurationStrategy implements DrawStrategy {

    private final UserMetasMapper userMetasMapper;

    @Override
    public PrizeTypeEnum getType() {
        return PrizeTypeEnum.RAINBOW_ID_DURATION;
    }

    @Override
    public void draw(Users users, Long value) {
        log.info("用户{}抽奖，获得彩虹ID时长{}天", users.getUsername(), value);
        LocalDateTime deadline = LocalDateTime.now().plusDays(value);
        // 插入或更新 user_metas 表，meta_key = "PERSONALIZED_USERNAME"
        LambdaQueryWrapper<UserMetas> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserMetas::getUid, users.getId());
        queryWrapper.eq(UserMetas::getMetaKey, ConstantUtils.PERSONALIZED_USERNAME);
        UserMetas userMetas = userMetasMapper.selectOne(queryWrapper);
        if (userMetas == null){
            //新增 user_metas
            userMetas = new UserMetas();
            userMetas.setUid(users.getId());
            userMetas.setMetaKey(ConstantUtils.PERSONALIZED_USERNAME);
            userMetas.setStatus(0);
            userMetas.setDeadline(deadline);
            userMetasMapper.insert(userMetas);
        } else {
            //更新 user_metas
            userMetas.setStatus(0);
            LocalDateTime userMetasDeadline = userMetas.getDeadline();
            if (userMetasDeadline.isBefore(deadline)){
                userMetasDeadline = deadline;
            }
            userMetas.setDeadline(userMetasDeadline.plusDays(value));
            userMetas.setUpdatedAt(deadline);
            userMetasMapper.updateById(userMetas);
        }
    }
}
