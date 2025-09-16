package com.wiiii.pt.plugins.service.lucky.impl.strategy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.mapper.UsersMapper;
import com.wiiii.pt.plugins.service.lucky.DrawStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 补签卡策略类
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceCardStrategy implements DrawStrategy {

    private final UsersMapper usersMapper;

    @Override
    public PrizeTypeEnum getType() {
        return PrizeTypeEnum.ATTENDANCE_CARD;
    }

    @Override
    public void draw(Users user, Long value) {
        log.info("用户{}抽奖，获得补签卡{}", user.getId(), value);
        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Users::getId, user.getId());
        queryWrapper.select(Users::getId, Users::getAttendanceCard);
        Users one = usersMapper.selectOne(queryWrapper);

        LambdaUpdateWrapper<Users> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper
                .eq(Users::getId, one.getId())
                .set(Users::getAttendanceCard, one.getAttendanceCard() + value.intValue());
        int update = usersMapper.update(updateWrapper);
        if (update > 0){
            log.info("用户{}抽奖，获得补签卡{}个,更新成功", user.getId(), value);
        } else {
            log.info("用户{}抽奖，获得补签卡{}个,更新失败", user.getId(), value);
        }
    }
}
