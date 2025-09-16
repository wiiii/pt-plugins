package com.wiiii.pt.plugins.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
/**
 * <p>
 * 银行-用户存款明细表
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@TableName("t_bank_deposit")
public class BankDeposit extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 存款金额
     */
    @TableField("deposit_mana")
    private BigDecimal depositMana;

    /**
     * 已取走金额
     */
    @TableField("drawn_mana")
    private BigDecimal drawnMana;

    /**
     * 是否全部取走
     */
    @TableField("all_drawn_tag")
    private Boolean allDrawnTag;
}
