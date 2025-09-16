package com.wiiii.pt.plugins.entity.lucky;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.wiiii.pt.plugins.entity.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 奖品领取记录表
 * </p>
 *
 * @author wiiii
 * @since 2025-07-02
 */
@Getter
@Setter
@ToString
@TableName("t_plugins_prize_receipt_record")
public class PluginsPrizeReceiptRecord extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = -4176520022995315598L;
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 中奖人id
     */
    private Long userId;

    /**
     * 奖品类型
     */
    @NotBlank(message = "奖品类型不能为空")
    private String prizeType;

    /**
     * 中奖名称
     */
    @NotBlank(message = "中奖名称不能为空")
    private String prizeName;

    /**
     * 中奖值
     */
    private String prizeValue;

    /**
     * 中奖信息
     */
    private String prizeMsg;

    /**
     * 中奖时间(奖品日期)
     */
    private String winningTime;

    /**
     * 是否中奖 1:中奖,0:未中奖,2:开奖中
     */
    private Integer winner;

    /**
     * 领取时间
     */
    private LocalDateTime receiptTime;

    /**
     * 乐观锁
     */
    private Long version;
}
