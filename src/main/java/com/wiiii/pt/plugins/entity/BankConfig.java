package com.wiiii.pt.plugins.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 *  银行初始化配置表
 * </p>
 *
 * @author Dope
 * @since 2025-03-03
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@TableName("t_bank_config")
public class BankConfig extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 用户信息表名
     */
    @TableField("user_detail_table")
    private String userDetailTable;

    /**
     * 用户ID字段名称
     */
    @TableField("user_id_column")
    private String userIdColumn;

    /**
     * 魔力值字段名称
     */
    @TableField("user_mana_column")
    private String userManaColumn;

    /**
     * 做种积分字段名称
     */
    @TableField("seeding_points_column")
    private String seedingPointsColumn;

    /**
     * 魔力池初始值
     */
    @TableField("init_mana")
    private BigDecimal initMana;

    /**
     * 存款利率
     */
    @TableField("deposit_rate")
    private BigDecimal depositRate;

    /**
     * 贷款利率
     */
    @TableField("interest_rate")
    private BigDecimal interestRate;

    @Version
    @TableField("version")
    private Long version;
}
