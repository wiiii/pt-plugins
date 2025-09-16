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
 *  银行-用户信息表
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@TableName("t_bank_user_detail")
public class BankUserDetail extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 开户账号
     */
    @TableField("account")
    private String account;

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
     * 贷款金额
     */
    @TableField("loan_mana")
    private BigDecimal loanMana;

    /**
     * 版本号
     */
    @Version
    @TableField("version")
    private Long version;
}
