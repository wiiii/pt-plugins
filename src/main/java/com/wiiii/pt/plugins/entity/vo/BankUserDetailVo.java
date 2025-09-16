package com.wiiii.pt.plugins.entity.vo;

import com.baomidou.mybatisplus.annotation.*;
import com.wiiii.pt.plugins.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 * 银行-用户信息表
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
public class BankUserDetailVo extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 开户账号
     */
    private String account;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 存款金额
     */
    private BigDecimal depositMana;

    /**
     * 贷款金额
     */
    private BigDecimal loanMana;

    /**
     * 当前星焱
     */
    private BigDecimal seedBonus;

    /**
     * 存款利息
     */
    private BigDecimal depositInterest;


    /**
     * 贷款利息
     */
    private BigDecimal loanInterest;

    /**
     * 版本号
     */
    private Long version;
}
