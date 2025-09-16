package com.wiiii.pt.plugins.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author ClearRain
 * @version v1.0.0
 * @description: DetailVO
 * @date 2025/3/18 09:06
 */
@Data
public class DetailVO {
    private Long id;
    private BigDecimal amount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
