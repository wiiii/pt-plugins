package com.wiiii.pt.plugins.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author wiiii
 * @since 2025-09-14
 */
@Getter
@Setter
@ToString
@TableName("users")
@Accessors(chain = true)
public class Users implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("username")
    private String username;

    @TableField("passhash")
    private String passhash;

    @TableField("secret")
    private String secret;

    @TableField("auth_key")
    private String authKey;

    @TableField("class")
    private Integer clazz;

    @TableField("max_class_once")
    private Byte maxClassOnce;

    @TableField("uploaded")
    private BigDecimal uploaded;

    @TableField("downloaded")
    private BigDecimal downloaded;

    @TableField("enabled")
    private String enabled;

    @TableField("passkey")
    private String passkey;

    @TableField("download")
    private Integer download;

    @TableField("upload")
    private BigDecimal upload;

    @TableField("invites")
    private Integer invites;

    @TableField("invited_by")
    private Integer invitedBy;

    @TableField("gender")
    private String gender;

    @TableField("vip_added")
    private String vipAdded;

    @TableField("vip_until")
    private LocalDateTime vipUntil;

    /**
     * 魔力值
     */
    @TableField("seedbonus")
    private BigDecimal seedbonus;

    @TableField("attendance_card")
    private Integer attendanceCard;

    @TableField("seed_points")
    private BigDecimal seedPoints;

}
