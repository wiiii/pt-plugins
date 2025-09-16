package com.wiiii.pt.plugins.service.lucky.impl.strategy;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wiiii.pt.plugins.common.constant.ConstantUtils;
import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.mapper.UsersMapper;
import com.wiiii.pt.plugins.service.lucky.DrawStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Slf4j
@Service
@RequiredArgsConstructor
public class VipDaysStrategy implements DrawStrategy {

    private final UsersMapper usersMapper;

    private final MagicValueStrategy magicValueStrategy;

    @Override
    public PrizeTypeEnum getType() {
        return PrizeTypeEnum.VIP_DAYS;
    }

    @Override
    public void draw(Users user, Long value) {
        log.info("用户{}抽奖，获得VIP{}天", user.getId(), value);
        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Users::getId, user.getId());
        queryWrapper.select(Users::getId, Users::getClazz, Users::getVipUntil, Users::getVipAdded);
        Users one = usersMapper.selectOne(queryWrapper);
        log.info("用户{}抽奖，获得VIP{}天,用户信息：{}", user.getId(), value, JSONUtil.toJsonStr(one));
        String vipAdded = one.getVipAdded();
        LocalDateTime vipUntil = one.getVipUntil();
        // 不是VIP和已是VIP续抽
        if (one.getClazz() < 10 ||
                (one.getClazz() == 10 && ConstantUtils.YES.equalsIgnoreCase(vipAdded))) {
            one.setClazz(10); // 设置为 VIP
        } else if (one.getClazz() == 10 && ConstantUtils.NO.equalsIgnoreCase(vipAdded)) {
            log.info("用户{}已经是永久VIP，不能再升级", one.getId());
            magicValueStrategy.draw(one, value * ConstantUtils.L_2888);
            return;
        } else {
            log.info("用户{}已经大于VIP，不能再升级", one.getId());
            magicValueStrategy.draw(one, value * ConstantUtils.L_2888);
            return;
        }
        // 如果是vip 则时长增加
        LocalDateTime localDateTime = LocalDateTime.now().plusDays(value);
        if (vipUntil == null) {
            vipUntil = localDateTime;
        } else {
            vipUntil = vipUntil.plusDays(value);
        }
        LambdaUpdateWrapper<Users> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(Users::getClazz, 10)
                .set(Users::getVipUntil, vipUntil)
                .set(Users::getVipAdded, ConstantUtils.YES)
                .eq(Users::getId, one.getId());
        usersMapper.update(updateWrapper);
        log.info("用户{}抽奖，获得VIP{}天,更新完毕", one.getId(), value);
    }
}
