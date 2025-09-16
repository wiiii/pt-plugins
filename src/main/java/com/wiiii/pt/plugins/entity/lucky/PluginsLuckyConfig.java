package com.wiiii.pt.plugins.entity.lucky;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.wiiii.pt.plugins.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

/**
 * <p>
 *
 * </p>
 *
 * @author wiiii
 * @since 2025-05-24
 */
@Getter
@Setter
@ToString
@TableName("t_plugins_lucky_config")
public class PluginsLuckyConfig extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = -5670507787124126322L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 配置名称
     */
    private String name;

    /**
     * 配置数值
     */
    private String value;

    /**
     * 类型
     */
    private String type;

    /**
     * 描述
     */
    @TableField("`desc`")
    private String desc;

    /**
     * 乐观锁
     */
    private Long version;
}
