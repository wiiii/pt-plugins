package com.wiiii.pt.plugins.common.bo;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 基础银行操作参数
 */
@Data
public class BaseBankOperateBO {

    private Long userId;

    @NotNull(message = "金额不能为空")
    @Min(value = 1000, message = "金额不能小于{value}")
    private BigDecimal amount;
}
