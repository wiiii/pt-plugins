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
 * 用户利息结算明细表
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@TableName("t_bank_interest")
public class BankInterest extends BaseEntity implements Serializable {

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
     * 利息结算金额
     */
    @TableField("interest_mana")
    private BigDecimal interestMana;

    /**
     * 是否已发放
     */
    @TableField("send_tag")
    private Boolean sendTag;
}
