package com.wiiii.pt.plugins.entity.lucky.vo;

import com.wiiii.pt.plugins.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 * 抽奖记录表
 * </p>
 *
 * @author wiiii
 * @since 2025-05-24
 */
@Getter
@Setter
@ToString
public class PluginsLuckyDrawRecordVo extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = -6988787803896284867L;

    /**
     * 花费魔力
     */
    private BigDecimal costMagic;

    /**
     * 奖品编号
     */
    private Long prizeId;

    /**
     * 奖品类型（冗余字段）
     */
    private String prizeType;

    /**
     * 奖品名称（冗余字段）
     */
    private String prizeName;

    /**
     * 奖品值（如天数、数量等）
     */
    private Long prizeValue;

    /**
     * 奖品单位（如天、个等）
     */
    private String unitName;
}
