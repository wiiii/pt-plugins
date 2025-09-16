package com.wiiii.pt.plugins.entity.vo;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;


@Data
public class BankDepositAndDrawnVo implements Serializable {

    @Serial
    private static final long serialVersionUID = -5474723236549370513L;

    /**
     *
     * 用户号
     */
    @TableId
    private Long userId;

    /**
     * 类型:01:存款, 02取款
     */
    private String type;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 时间
     */
    private String time;

}
