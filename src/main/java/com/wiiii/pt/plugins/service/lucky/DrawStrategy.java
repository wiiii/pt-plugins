package com.wiiii.pt.plugins.service.lucky;

import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import com.wiiii.pt.plugins.entity.Users;

public interface DrawStrategy {
    /**
     * 获取策略类型
     * @return
     */
    PrizeTypeEnum getType();

    /**
     * 抽奖
     * @param user
     * @param value
     */
    void draw(Users user, Long value);

}
