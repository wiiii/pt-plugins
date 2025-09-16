package com.wiiii.pt.plugins.entity.lucky;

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
 * 
 * </p>
 *
 * @author wiiii
 * @since 2025-05-29
 */
@Getter
@Setter
@ToString
@TableName("user_metas")
public class UserMetas implements Serializable {

    @Serial
    private static final long serialVersionUID = -1203837165691116924L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long uid;

    private String metaKey;

    private Integer status;

    private LocalDateTime deadline;

    private String metaValue;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
