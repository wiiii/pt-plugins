package com.wiiii.pt.plugins.entity.nexus;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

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
public class Torrents implements Serializable {

        private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Integer[] infoHash;

    private String name;

    private String filename;

    private String saveAs;

    private String cover;

    private String descr;

    private String smallDescr;

    private String oriDescr;

    private Short category;

    private Integer source;

    private Integer medium;

    private Integer codec;

    private Integer standard;

    private Integer processing;

    private Integer team;

    private Integer audiocodec;

    private Long size;

    private LocalDateTime added;

    private String type;

    private Short numfiles;

    private Integer comments;

    private Integer views;

    private Integer hits;

    private Integer timesCompleted;

    private Integer leechers;

    private Integer seeders;

    private LocalDateTime lastAction;

    private String visible;

    private String banned;

    private Long owner;

    private Integer[] nfo;

    private Integer spState;

    private Integer promotionTimeType;

    private LocalDateTime promotionUntil;

    private String anonymous;

    private Integer url;

    private String posState;

    private LocalDateTime posStateUntil;

    private Integer cacheStamp;

    private String picktype;

    private LocalDateTime picktime;

    private LocalDateTime lastReseed;

    private String ptGen;

    private String technicalInfo;

    private Integer hr;

    private Integer approvalStatus;

    private Integer price;

    private String piecesHash;
}
