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

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class MagicValueStrategy implements DrawStrategy {

    private final UsersMapper usersMapper;

    @Override
    public PrizeTypeEnum getType() {
        return PrizeTypeEnum.MAGIC_VALUE;
    }

    /**
     * 抽奖策略：魔力值
     *
     * @param user
     * @param value
     */
    @Override
    public void draw(Users user, Long value) {
        log.info("用户{}抽奖，获得魔力值{}", user.getUsername(), value);
        BigDecimal bonus = new BigDecimal(value);
        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Users::getId, user.getId());
        queryWrapper.select(Users::getId, Users::getSeedbonus);
        Users one = usersMapper.selectOne(queryWrapper);
        // 更新用户魔力值到数据库
        LambdaUpdateWrapper<Users> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Users::getId, one.getId())
                .set(Users::getSeedbonus, one.getSeedbonus().add(bonus));
        int update = usersMapper.update(updateWrapper);
        if (update > 0){
            log.info("用户{}抽奖，获得魔力值{}个,更新成功", user.getId(), value);
        } else {
            log.info("用户{}抽奖，获得魔力值{}个,更新失败", user.getId(), value);
        }
    }
}
