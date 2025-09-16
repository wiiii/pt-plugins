package com.wiiii.pt.plugins.entity.nexus;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import jakarta.validation.constraints.NotBlank;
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
 * @since 2025-07-13
 */
@Getter
@Setter
@ToString
public class Shoutbox implements Serializable {

    @Serial
    private static final long serialVersionUID = 2212795100501968901L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userid;

    private Long date;

    /**
     * @description: 喊话内容
     * @author wiiii
     * @date 2025/7/13 15:11
     * @version 1.0
     */
    @NotBlank(message = "喊话内容不能为空")
    private String text;

    /**
     * @description: sb 和 hb
     * @author wiiii
     * @date 2025/7/13 14:48
     * @version 1.0
     */
    private String type;
}
