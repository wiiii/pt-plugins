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

@Slf4j
@Service
@RequiredArgsConstructor
public class InviteCodeStrategy implements DrawStrategy {


    private final UsersMapper usersMapper;

    @Override
    public PrizeTypeEnum getType() {
        return PrizeTypeEnum.INVITE_CODE;
    }

    @Override
    public void draw(Users user, Long value) {
        log.info("用户{}抽奖，获得邀请码{}个", user.getId(), value);
        // 同时插入 invites 表生成邀请码记录
        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Users::getId, user.getId());
        queryWrapper.select(Users::getId, Users::getInvites);
        Users one = usersMapper.selectOne(queryWrapper);
        // 更新用户邀请码到数据库
        LambdaUpdateWrapper<Users> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Users::getId, one.getId())
                .set(Users::getInvites, one.getInvites() +  value.intValue());
        int update = usersMapper.update(updateWrapper);
        if (update == 1) {
            log.info("用户{}抽奖，获得邀请码{}个,更新成功", user.getId(), value);
        } else {
            log.info("用户{}抽奖，获得邀请码{}个,更新失败", user.getId(), value);
        }
    }
}
