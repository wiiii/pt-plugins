package com.wiiii.pt.plugins.entity.lucky;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 
 * </p>
 *
 * @author wiiii
 * @since 2025-06-07
 */
@Getter
@Setter
@ToString
public class Medals implements Serializable {

        private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String name;

    private Integer getType;

    private String description;

    private String imageLarge;

    private String imageSmall;

    private Integer price;

    private Integer displayOnMedalPage;

    private Integer duration;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime saleBeginTime;

    private LocalDateTime saleEndTime;

    private Integer inventory;

    private Double bonusAdditionFactor;

    private Double giftFeeFactor;
}
