package com.wiiii.pt.plugins.entity.lucky;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import com.wiiii.pt.plugins.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 *
 * </p>
 *
 * @author wiiii
 * @since 2025-05-24
 */
@Getter
@Setter
@ToString
@TableName("t_plugins_lucky_prize_config")
public class PluginsLuckyPrizeConfig extends BaseEntity implements Serializable {


    @Serial
    private static final long serialVersionUID = -1109441505415628124L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 奖品名称
     */
    @TableField("name") // 显式映射到数据库字段 prize_type
    private String name;

    /**
     * 奖品类型: 01-魔力值, 02-VIP天数, 03-上传量, 04-彩虹ID时长, 05-补签卡, 06-邀请码, 99-未中奖
     */
    @TableField("prize_type") // 显式映射到数据库字段 prize_type
    private PrizeTypeEnum prizeType;

    /**
     * 单位名称 '01-魔力, 02-天, 03-GB, 04-天, 05-天, 06-个, 99-'
     */
    @TableField("unit_name")
    private String unitName;

    /**
     * 概率百分比，如 50.00 表示 50%
     */
    @TableField("probability")
    private BigDecimal probability;

    /**
     * 奖品值（如数量、天数等）
     */
    @TableField("value")
    private Long value;

    /**
     * 乐观锁
     */
    private Long version;
}
