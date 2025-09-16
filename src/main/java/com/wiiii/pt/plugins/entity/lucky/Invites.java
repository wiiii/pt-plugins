package com.wiiii.pt.plugins.entity.lucky;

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
 * @since 2025-06-07
 */
@Getter
@Setter
@ToString
public class Invites implements Serializable {

    @Serial
    private static final long serialVersionUID = 2955055735691709657L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 邀请人
     */
    private Long inviter;

    /**
     * 被邀请人
     */
    private String invitee;

    /**
     * 邀请码
     */
    private String hash;

    /**
     * 邀请时间
     */
    private LocalDateTime timeInvited;

    /**
     * 是否有效
     */
    private Integer valid;

    /**
     * 被邀请人注册的uid
     */
    private Integer inviteeRegisterUid;

    /**
     * 注册邮箱
     */
    private String inviteeRegisterEmail;

    /**
     * 注册用户名
     */
    private String inviteeRegisterUsername;

    /**
     * 过期时间
     */
    private LocalDateTime expiredAt;

    /**
     *
     */
    private LocalDateTime createdAt;

    /**
     * 预注册邮箱
     */
    private String preRegisterEmail;

    /**
     * 预注册用户名
     */
    private String preRegisterUsername;

}
