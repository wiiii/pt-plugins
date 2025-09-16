package com.wiiii.pt.plugins.common.constant;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * @author wiiii
 * @version 1.0
 * @description: 常量类
 * @date 2025/6/7 18:02
 */
public final class ConstantUtils {

    public static final String MAO_HAO = ":";

    /**
     * 抽奖配置信息
     */
    public static final String LUCKY_DRAW_CONFIG = "lucky_draw_config";


    /**
     * 每次抽奖花费魔力
     */
    public static final String COST_MAGIC = "cost_magic";

    /**
     * 魔力折扣
     */
    public static final String DISCOUNT = "discount";

    /**
     * @description: 临时邀请码有效期
     * @author wiiii
     * @date 2025/7/28 17:17
     * @version 1.0
     */
    public static final String TEMP_CODE_EXPIRE_DAY = "TEMP_CODE_EXPIRE_DAY";

    /**
     * 1GB的大小
     */
    public static final BigDecimal ONE_GB = new BigDecimal(1 << 30);

    /**
     * 18888L
     */
    public static final long L_18888 = 18888L;

    /**
     * 8888L
     */
    public static final long L_8888 = 8888L;

    /**
     * 2888L
     */
    public static final long L_2888 = 2888L;


    /**
     * @description:
     * @author wiiii
     * @date 2025/6/8 23:08
     * @version 1.0
     */
    public static final long L_100000 = 100000L;

    /**
     * PERSONALIZED_USERNAME
     */
    public static final String PERSONALIZED_USERNAME = "PERSONALIZED_USERNAME";

    /**
     * CHANGE_USERNAME
     */
    public static final String CHANGE_USERNAME = "CHANGE_USERNAME";


    /**
     * @description: PLUGINS
     * @author wiiii
     * @date 2025/7/2 14:06
     * @version 1.0
     */
    public static final String PLUGINS = "PLUGINS";

    /**
     * PluginsLuckyPrizeConfig
     */
    public static final String PLUGINS_LUCKY_PRIZE_CONFIG = PLUGINS + ":LUCKY:PRIZE_CONFIG";


    /**
     * @description: FIRST_REGIST
     * @author wiiii
     * @date 2025/7/2 14:06
     * @version 1.0
     */
    public static final String FIRST_REGIST = "FIRST_REGIST";

    /**
     * @description: yes
     * @author wiiii
     * @date 2025/7/3 0:54
     * @version 1.0
     */
    public static final String YES = "yes";

    /**
     * @description: no
     * @author wiiii
     * @date 2025/7/3 0:54
     * @version 1.0
     */
    public static final String NO = "no";

    /**
     * @description: lucky_every_day_config
     * @author wiiii
     * @date 2025/7/3 13:17
     * @version 1.0
     */
    public static final String LUCKY_EVERY_DAY = "LUCKY_EVERY_DAY";

    /**
     * @description: 每日参与人数统计
     * @author wiiii
     * @date 2025/7/7 16:52
     * @version 1.0
     */
    public static final String LUCKY_EVERY_DAY_COUNT = "LUCKY_EVERY_DAY_COUNT";

    /**
     * @description: 喊话类型:sb
     * @author wiiii
     * @date 2025/7/13 14:49
     * @version 1.0
     */
    public static final String SB = "sb";

    /**
     * @description: 喊话类型:hb
     * @author wiiii
     * @date 2025/7/13 14:49
     * @version 1.0
     */
    public static final String HB = "hb";


    /**
     * @description: 求魔力
     * @author wiiii
     * @date 2025/7/13 15:08
     * @version 1.0
     */
    public static final String ASK_FOR_MAGIC = "求魔力";

    /**
     * @description: 求上传
     * @author wiiii
     * @date 2025/7/13 15:08
     * @version 1.0
     */
    public static final String ASK_FOR_UPLOAD = "求上传";


    /**
     * @description:
     * @author wiiii
     * @date 2025/9/14 12:28
     * @version 1.0
     */
    public static final String SHOUT_BOX = "SHOUT_BOX";


    /**
     * @description: 喊话最多给5000魔力
     * @author wiiii
     * @date 2025/7/13 16:06
     * @version 1.0
     */
    public static final String SHOUT_MAGIC_MAX = "SHOUT_MAGIC_MAX";

    /**
     * @description: 喊话最多给5g上传
     * @author wiiii
     * @date 2025/7/13 16:08
     * @version 1.0
     */
    public static final String SHOUT_UPLOAD_MAX = "SHOUT_UPLOAD_MAX";


}
