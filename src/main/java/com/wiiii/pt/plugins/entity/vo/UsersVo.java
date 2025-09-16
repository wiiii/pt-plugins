package com.wiiii.pt.plugins.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class UsersVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 4614434880679729770L;

    /**
     * 用户编码
     */
    private Long userId;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 当前星焱
     */
    private BigDecimal seedBonus;

}
