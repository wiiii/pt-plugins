package com.wiiii.pt.plugins.service.lucky.impl.strategy;

import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.service.lucky.DrawStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NoPrizeStrategy implements DrawStrategy {

    @Override
    public PrizeTypeEnum getType() {
        return PrizeTypeEnum.NO_PRIZE;
    }

    @Override
    public void draw(Users user, Long value) {
        log.info("用户{}抽奖，获得无奖品", user.getUsername());
    }


}
