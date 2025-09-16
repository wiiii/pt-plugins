package com.wiiii.pt.plugins.entity.nexus;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户种子保种记录表
 * </p>
 *
 * @author wiiii
 * @since 2025-08-24
 */
@Getter
@Setter
@ToString
@TableName("t_plugins_torrents_keep_record")
public class PluginsTorrentsKeepRecord implements Serializable {


    @Serial
    private static final long serialVersionUID = -1565775880112118121L;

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
     * 种子id
     */
    private Integer torrentId;

    /**
     * 种子类型：01：官种，02：非官种
     */
    private Integer torrentType;

    /**
     * 种子大小
     */
    private Long torrentSize;

    /**
     * 保种时间yyyy-mm-dd
     */
    private String keepDate;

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
