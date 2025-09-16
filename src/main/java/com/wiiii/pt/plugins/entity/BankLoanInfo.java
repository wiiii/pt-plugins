package com.wiiii.pt.plugins.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.wiiii.pt.plugins.common.enums.LoanInfoStatusEnum;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;


@Getter
@Setter
@ToString
@Accessors(chain = true)
@TableName("t_bank_loan_info")
public class BankLoanInfo extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = -4680470653488624970L;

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
     * 贷款金额
     */
    @TableField("loan_amt")
    @Min(value = 10000, message = "贷款金额不能小于{value}")
    private BigDecimal loanAmt;

    /**
     * 贷款利息
     */
    @TableField("loan_interest")
    private BigDecimal loanInterest;

    /**
     * 贷款期限
     */
    @TableField("loan_term")
    @Min(value = 1, message = "贷款期限不能小于{value}月")
    @Max(value = 12, message = "贷款期限不能大于{value}月")
    private String loanTerm;

    /**
     * 借据状态,1:正常,2:逾期,3:结清
     */
    @TableField("loan_status")
    private LoanInfoStatusEnum loanStatus;

    /**
     * 逾期罚息
     */
    @TableField("loan_penalty_interest")
    private BigDecimal loanPenaltyInterest;

    /**
     * 始贷日期
     */
    @TableField("loan_start_date")
    private String loanStartDate;

    /**
     * 结束日期
     */
    @TableField("loan_end_date")
    private String loanEndDate;

}
