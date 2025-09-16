package com.wiiii.pt.plugins.entity.lucky;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.wiiii.pt.plugins.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 抽奖记录表
 * </p>
 *
 * @author wiiii
 * @since 2025-05-24
 */
@Getter
@Setter
@ToString
@TableName("t_plugins_lucky_draw_record")
public class PluginsLuckyDrawRecord extends BaseEntity implements Serializable {


    @Serial
    private static final long serialVersionUID = -2846022933379864226L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 消耗魔力值
     */
    private BigDecimal costMagic;

    /**
     * 奖品编号
     */
    private Long prizeId;

    /**
     * 奖品类型（冗余字段）
     */
    private String prizeType;

    /**
     * 奖品名称（冗余字段）
     */
    private String prizeName;

    /**
     * 奖品值（如天数、数量等）
     */
    private Long prizeValue;

    /**
     * 奖品单位（如天、个等）
     */
    private String unitName;

    /**
     * 抽奖时间
     */
    private LocalDateTime drawTime;

    /**
     * 领取时间
     */
    private LocalDateTime claimTime;

    /**
     * IP 地址（可选）
     */
    private String ipAddress;

    /**
     * 设备标识（可选）
     */
    private String deviceId;

    /**
     * 扩展信息（JSON 格式存储）
     */
    private String extraInfo;

    /**
     * 乐观锁
     */
    private Long version;
}
