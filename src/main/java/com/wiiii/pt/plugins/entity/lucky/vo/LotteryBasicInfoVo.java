package com.wiiii.pt.plugins.entity.lucky.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class LotteryBasicInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = -2812268782821714400L;

    /**
     * 用户编码
     */
    private long userId;

    /**
     * 当前魔力
     */
    private BigDecimal seedBonus;

    /**
     * 消耗魔力值
     */
    private BigDecimal costMagic;

    /**
     * 折扣
     */
    private BigDecimal discount;
}
