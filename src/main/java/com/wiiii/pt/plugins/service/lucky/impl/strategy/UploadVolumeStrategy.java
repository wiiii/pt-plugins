package com.wiiii.pt.plugins.service.lucky.impl.strategy;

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

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadVolumeStrategy implements DrawStrategy {

    private final UsersMapper usersMapper;

    @Override
    public PrizeTypeEnum getType() {
        return PrizeTypeEnum.UPLOAD_VOLUME;
    }

    @Override
    public void draw(Users user, Long value) {
        log.info("用户{}抽奖，获得上传量{}GB", user.getId(), value);
        BigDecimal upload = new BigDecimal(value);
        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Users::getId, user.getId());
        queryWrapper.select(Users::getId, Users::getUploaded);
        Users one = usersMapper.selectOne(queryWrapper);

        LambdaUpdateWrapper<Users> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Users::getId, user.getId());
        updateWrapper.set(Users::getUploaded, one.getUploaded().add(upload.multiply(ConstantUtils.ONE_GB)));
        int update = usersMapper.update(updateWrapper);
        if (update > 0){
            log.info("用户{}抽奖，获得上传量{}GB,更新成功", user.getId(), value);
        } else {
            log.info("用户{}抽奖，获得上传量{}GB,更新失败", user.getId(), value);
        }
    }
}
