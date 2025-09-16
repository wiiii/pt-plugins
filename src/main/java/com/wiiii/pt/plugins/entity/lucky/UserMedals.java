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
 * @since 2025-06-07
 */
@Getter
@Setter
@ToString
@TableName("user_medals")
public class UserMedals implements Serializable {

    @Serial
    private static final long serialVersionUID = -8693831106697661020L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Integer uid;

    private Integer medalId;

    private LocalDateTime expireAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Integer status;

    private Integer priority;
}
