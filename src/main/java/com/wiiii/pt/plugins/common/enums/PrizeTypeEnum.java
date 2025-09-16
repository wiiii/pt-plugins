package com.wiiii.pt.plugins.common.enums;

import java.util.Arrays;
import java.util.Objects;

/**
 * @description: 
 * @author wiiii
 * @date 2025/6/7 18:14
 * @version 1.0
 */
public enum PrizeTypeEnum implements EnumInterface {

    MAGIC_VALUE("01", "魔力值", "魔力"),
    VIP_DAYS("02", "VIP", "天"),
    UPLOAD_VOLUME("03", "上传量", "GB"),
    RAINBOW_ID_DURATION("04", "彩虹ID有效期", "天"),
    ATTENDANCE_CARD("05", "补签卡", "个"),
    INVITE_CODE("06", "邀请码", "个"),
    TEMP_INVITE_CODE("07", "临时邀请码", "个"),
    USER_MEDALS("08", "勋章", "个"),
    CHANGE_USERNAME_CARD("09", "改名卡", "个"),
    NO_PRIZE("99", "未中奖", "");

    private final String code;
    private final String name;
    private final String unitName;

    PrizeTypeEnum(String code, String name, String unitName) {
        this.code = code;
        this.name = name;
        this.unitName = unitName;
    }

    public static PrizeTypeEnum fromCode(String code) {
        return Arrays.stream(values())
                .filter(type -> Objects.equals(type.code, code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效的奖品类型"));
    }


    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getName() {
        return name;
    }

    public String getUnitName() {
        return unitName;
    }
}
