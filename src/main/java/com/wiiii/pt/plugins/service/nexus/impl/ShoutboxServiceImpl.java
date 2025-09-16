package com.wiiii.pt.plugins.service.nexus.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.constant.ConstantRedisKey;
import com.wiiii.pt.plugins.common.constant.ConstantUtils;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyConfig;
import com.wiiii.pt.plugins.entity.nexus.Shoutbox;
import com.wiiii.pt.plugins.entity.vo.UsersVo;
import com.wiiii.pt.plugins.mapper.PluginsLuckyConfigMapper;
import com.wiiii.pt.plugins.mapper.ShoutboxMapper;
import com.wiiii.pt.plugins.service.bank.IUsersService;
import com.wiiii.pt.plugins.service.nexus.IShoutboxService;
import com.wiiii.pt.plugins.utils.DateUtil;
import com.wiiii.pt.plugins.utils.RedisUtil;
import com.wiiii.pt.plugins.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author wiiii
 * @since 2025-07-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShoutboxServiceImpl extends ServiceImpl<ShoutboxMapper, Shoutbox> implements IShoutboxService {

    private final RedisUtil redisUtil;

    private final IUsersService iUsersService;

    private final PluginsLuckyConfigMapper pluginsLuckyConfigMapper;

    @Override
    public ResultVO<String> shout(Shoutbox shoutbox) {
        Users users = UserContext.get();
        if (users == null) {
            return ResultVO.errorMsg("用户不存在");
        }
        String text = shoutbox.getText();
        if (!(text.contains(ConstantUtils.ASK_FOR_MAGIC) || text.contains(ConstantUtils.ASK_FOR_UPLOAD))) {
            return ResultVO.errorMsg("喊话内容要包含,求魔力或求上传！");
        }
        Long id = users.getId();
        UsersVo userInfo = iUsersService.getUserInfo(id);
        String userName = userInfo.getUserName();
        String nowDateStr = DateUtil.getNowDateStr();
        String key = ConstantRedisKey.SHOUT + ConstantUtils.MAO_HAO + nowDateStr + ConstantUtils.MAO_HAO + id;
        String shoutConfig = ConstantUtils.SHOUT_BOX + ConstantUtils.MAO_HAO + "SHOUT_CONFIG";
        Integer count = 0;
        String adminText = "";
        String askForMagic = "0";
        String askForUpload = "0";
        DecimalFormat df = new DecimalFormat("0.00");
        List<PluginsLuckyConfig> pluginsLuckyConfigs = new ArrayList<>();
        if (redisUtil.hasKey(shoutConfig)) {
            String pluginsLuckyConfigStr = (String) redisUtil.get(shoutConfig);
            pluginsLuckyConfigs = JSONUtil.toList(pluginsLuckyConfigStr, PluginsLuckyConfig.class);
            log.info("从缓存中获取,喊话配置信息!:{}", pluginsLuckyConfigs);
        } else {
            LambdaQueryWrapper<PluginsLuckyConfig> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(PluginsLuckyConfig::getType, ConstantUtils.SHOUT_BOX);
            pluginsLuckyConfigs = pluginsLuckyConfigMapper.selectList(lambdaQueryWrapper);
            redisUtil.setExpireAtMidnight(shoutConfig, JSONUtil.toJsonStr(pluginsLuckyConfigs));
        }
        // 默认 2000魔力
        String shoutMagicMax = "2000";
        String shoutUploadMax = "2";
        for (PluginsLuckyConfig pluginsLuckyConfig : pluginsLuckyConfigs) {
            String name = pluginsLuckyConfig.getName();
            if (ConstantUtils.SHOUT_MAGIC_MAX.equals(name)) {
                shoutMagicMax = pluginsLuckyConfig.getValue();
            } else if (ConstantUtils.SHOUT_UPLOAD_MAX.equals(name)) {
                shoutUploadMax = pluginsLuckyConfig.getValue();
            }
        }
        if (redisUtil.hasKey(key)) {
            count = (Integer) redisUtil.get(key);
            redisUtil.setExpireAtMidnight(key, count + 1);
            if (count >= 3) {
                // 实施惩罚，扣除魔力，
                double randomNum = -ThreadLocalRandom.current().nextDouble(Integer.parseInt(shoutMagicMax));
                // 使用DecimalFormat保留两位小数
                askForMagic = df.format(randomNum);
                log.info("用户id为：{}，今天已经喊话了{}次，获得魔力值{}！", id, count, randomNum);
                iUsersService.editMagic(id, new BigDecimal(askForMagic));
                adminText = String.format("@%s,你今天喊话了%s次,本次获得魔力值%s！", userName, count, askForMagic);
            } else {
                int randomNum = ThreadLocalRandom.current().nextInt(1, 192);
                adminText = String.format("@%s,你已经喊过了!龙宝不想理你！[em%d]", userName, randomNum);
            }
        } else {
            // 魔力奖励或者扣除
            if (text.contains(ConstantUtils.ASK_FOR_MAGIC)) {
                int randomNum = ThreadLocalRandom.current().nextInt(-1000 * 100, Integer.parseInt(shoutMagicMax) * 100 + 1);
                // 使用DecimalFormat保留两位小数
                askForMagic = df.format(randomNum / 100.0);
                iUsersService.editMagic(id, new BigDecimal(askForMagic));
            } else if (text.contains(ConstantUtils.ASK_FOR_UPLOAD)) {
                int randomNum = ThreadLocalRandom.current().nextInt(-1 * 100, Integer.parseInt(shoutUploadMax) * 100 + 1);
                // 使用DecimalFormat保留两位小数
                askForUpload = df.format(randomNum / 100.0);
                iUsersService.editUploaded(id, new BigDecimal(askForUpload).multiply(ConstantUtils.ONE_GB).setScale(0, RoundingMode.HALF_UP));
            }
        }
        // 喊话:求魔力,上传
        shoutbox.setUserid(id);
        shoutbox.setType(ConstantUtils.SB);
        // 获取当前的时间戳
        long timeStampSecond = DateUtil.getNowTimeStampSecond();
        shoutbox.setDate(timeStampSecond);
        boolean save = save(shoutbox);
        if (save) {
            // @wiiii, 恭喜你,获得魔力:10000
            Shoutbox shoutbox1 = new Shoutbox();
            shoutbox1.setUserid(1L);
            shoutbox1.setType(ConstantUtils.SB);
            shoutbox1.setDate(timeStampSecond + 1);
            if (!StringUtils.hasText(adminText)) {
                adminText = getText(userInfo, text, askForMagic, askForUpload);
            }
            shoutbox1.setText(adminText);
            save(shoutbox1);
        }
        if (new BigDecimal(askForMagic).compareTo(BigDecimal.ZERO) > 0 || new BigDecimal(askForUpload).compareTo(BigDecimal.ZERO) > 0) {
            redisUtil.setExpireAtMidnight(key, count + 1);
        }
        return ResultVO.successMsg(adminText);
    }

    public String getText(UsersVo usersVo, String text, String magic, String upload) {
        if (text == null || usersVo == null) {
            return "";
        }
        String adminText = "";
        String format = "";
        // 随机发送一个表情
        int randomNum = ThreadLocalRandom.current().nextInt(1, 192);
        if (text.contains(ConstantUtils.ASK_FOR_MAGIC)) {
            format = new BigDecimal(magic).compareTo(BigDecimal.ZERO) > 0 ? "@%s,龙宝响应了你的请求,获得魔力:%s,[em%d]" : "@%s,龙宝邦邦给你两拳,获得魔力:%s,[em%d]";
            adminText = String.format(format, usersVo.getUserName(), magic, randomNum);
        } else if (text.contains(ConstantUtils.ASK_FOR_UPLOAD)) {
            format = new BigDecimal(upload).compareTo(BigDecimal.ZERO) > 0 ? "@%s,龙宝响应了你的请求,获得上传量:%sGB,[em%d]" : "@%s,龙宝邦邦给你两拳,获得上传量:%sGB,[em%d]";
            adminText = String.format(format, usersVo.getUserName(), upload, randomNum);
        }
        return adminText;
    }

}
