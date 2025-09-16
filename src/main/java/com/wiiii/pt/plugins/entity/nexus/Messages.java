package com.wiiii.pt.plugins.entity.nexus;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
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
 * @since 2025-07-02
 */
@Getter
@Setter
@ToString
public class Messages implements Serializable {

    @Serial
    private static final long serialVersionUID = 2682713217059833408L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private Long sender;

    private Long receiver;

    private LocalDateTime added;

    private String subject;

    private String msg;

    private String unread;

    private Integer location;

    private String saved;
}
