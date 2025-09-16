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
 * @since 2025-08-17
 */
@Getter
@Setter
@ToString
public class Peers implements Serializable {

    @Serial
    private static final long serialVersionUID = -8450944441565313139L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Integer torrent;

    private byte[] peerId;

    private String ip;

    private Short port;

    private Long uploaded;

    private Long downloaded;

    private Long toGo;

    private String seeder;

    private LocalDateTime started;

    private LocalDateTime lastAction;

    private LocalDateTime prevAction;

    private String connectable;

    private Integer userid;

    private String agent;

    private Integer finishedat;

    private Long downloadoffset;

    private Long uploadoffset;

    private String passkey;

    private String ipv4;

    private String ipv6;

    private Byte isSeedBox;
}
