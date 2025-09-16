package com.wiiii.pt.plugins.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class BankStatInfoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = -1727991047441131249L;

    /**
     * 总用户数
     */
    private Long totalUserNum;

    /**
     * 魔力池总存款
     */
    private BigDecimal totalMagicPool;

    /**
     * 总存款
     */
    private BigDecimal totalDeposit;

    /**
     * 总存款人数
     */
    private Long totalDepositNum;

    /**
     * 总贷款
     */
    private BigDecimal totalLoan;

    /**
     * 总贷款人数
     */
    private Long totalLoanNum;


    /**
     * 存款利率
     */
    private BigDecimal depositRate;

    /**
     * 贷款利率
     */
    private BigDecimal interestRate;
}
