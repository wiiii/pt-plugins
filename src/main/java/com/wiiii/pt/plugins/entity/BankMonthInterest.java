package com.wiiii.pt.plugins.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
/**
 * <p>
 *  月度利息结算记录
 * </p>
 *
 * @author Dope
 * @since 2025-03-07
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@TableName("t_bank_month_interest")
public class BankMonthInterest extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 利息结算金额
     */
    @TableField("interest_count")
    private BigDecimal interestCount;

}
