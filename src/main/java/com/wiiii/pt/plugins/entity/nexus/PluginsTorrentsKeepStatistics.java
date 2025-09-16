package com.wiiii.pt.plugins.entity.nexus;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户种子保种统计表
 * </p>
 *
 * @author wiiii
 * @since 2025-08-24
 */
@Getter
@Setter
@ToString
@TableName("t_plugins_torrents_keep_statistics")
public class PluginsTorrentsKeepStatistics implements Serializable {


    @Serial
    private static final long serialVersionUID = 4321513643711416162L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 保种类型:01:官种,02:非官种
     */
    private String keepType;

    /**
     * 保种时间yyyy-mm-dd
     */
    private String keepDate;

    /**
     * 描述保种个数:00全部,01:1-5个,02:6-10,03:11-15,04:16-20,05:大于20个
     */
    private String keepDesc;

    /**
     * 种子个数
     */
    private Integer torrentNum;

    /**
     * 种子大小
     */
    private BigDecimal torrentSize;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记
     */
    private Integer isDeleted;

    /**
     * 乐观锁
     */
    private Long version;
}
