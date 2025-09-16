package com.wiiii.pt.plugins.service.lucky;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.constant.ConstantUtils;
import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import com.wiiii.pt.plugins.common.factory.DrawStrategyFactory;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyConfig;
import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyDrawRecord;
import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyPrizeConfig;
import com.wiiii.pt.plugins.entity.lucky.vo.LotteryBasicInfoVo;
import com.wiiii.pt.plugins.mapper.PluginsLuckyConfigMapper;
import com.wiiii.pt.plugins.mapper.PluginsLuckyPrizeConfigMapper;
import com.wiiii.pt.plugins.mapper.UsersMapper;
import com.wiiii.pt.plugins.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class LotteryService {

    private final PluginsLuckyConfigMapper pluginsLuckyConfigMapper;

    private final PluginsLuckyPrizeConfigMapper pluginsLuckyPrizeConfigMapper;

    private final IPluginsLuckyDrawRecordService pluginsLuckyDrawRecordService;

    private final DrawStrategyFactory drawStrategyFactory;

    private final UsersMapper usersMapper;

    /**
     * 抽奖
     *
     * @return
     */
    public ResultVO<Object> drawPrize() {
        // 查询所有配置的奖品信息
        LambdaQueryWrapper<PluginsLuckyPrizeConfig> queryWrapper = new LambdaQueryWrapper<>();
        List<PluginsLuckyPrizeConfig> pluginsLuckyPrizeConfigs = pluginsLuckyPrizeConfigMapper.selectList(queryWrapper.eq(PluginsLuckyPrizeConfig::getIsDeleted, 0));
        if (CollectionUtils.isEmpty(pluginsLuckyPrizeConfigs)) {
            return ResultVO.errorMsg("未找到奖品配置,请联系管理员配置抽奖信息!");
        }
        BigDecimal totalProbability = pluginsLuckyPrizeConfigs.stream().map(PluginsLuckyPrizeConfig::getProbability).reduce(BigDecimal.ZERO, BigDecimal::add);
        // 随机获取奖品
        double random = Math.random() * totalProbability.doubleValue();
        double cumulative = 0.0;

        for (PluginsLuckyPrizeConfig prize : pluginsLuckyPrizeConfigs) {
            cumulative += prize.getProbability().doubleValue();
            if (random <= cumulative) {
                return ResultVO.success(prize);
            }
        }
        return ResultVO.success(getDefaultNoPrize());
    }

    private PluginsLuckyPrizeConfig getDefaultNoPrize() {
        PluginsLuckyPrizeConfig noPrize = new PluginsLuckyPrizeConfig();
        noPrize.setPrizeType(PrizeTypeEnum.NO_PRIZE);
        noPrize.setName("未中奖");
        return noPrize;
    }

    public ResultVO<Object> handleDraw(Integer size) {
        Users users = UserContext.get();
        log.info("用户{}开始抽奖", users.getUsername());
        List<PluginsLuckyDrawRecord> list = new ArrayList<>();
        LambdaQueryWrapper<PluginsLuckyConfig> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<PluginsLuckyConfig> pluginsLuckyConfigs = pluginsLuckyConfigMapper.selectList(lambdaQueryWrapper);
        lambdaQueryWrapper.eq(PluginsLuckyConfig::getType, ConstantUtils.LUCKY_DRAW_CONFIG);
        if (CollectionUtils.isEmpty(pluginsLuckyConfigs)) {
            return ResultVO.errorMsg("未找到抽奖配置,请联系管理员配置抽奖信息!");
        }
        // 默认 2000魔力
        String costMagic = "2000";
        String discount = "1.00";
        for (PluginsLuckyConfig pluginsLuckyConfig : pluginsLuckyConfigs) {
            String name = pluginsLuckyConfig.getName();
            if (ConstantUtils.COST_MAGIC.equals(name)) {
                costMagic = pluginsLuckyConfig.getValue();
            } else if (ConstantUtils.DISCOUNT.equals(name)) {
                discount = pluginsLuckyConfig.getValue();
            }
        }
        BigDecimal costMagicDecimal = new BigDecimal(costMagic).multiply(new BigDecimal(discount));
        // 记录抽奖配置信息
        log.info("当前抽奖信息, 抽奖消耗魔力:{}, 抽奖折扣:{}", costMagic, discount);
        // 扣除魔力
        LambdaQueryWrapper<Users> usersLambdaQueryWrapper = new LambdaQueryWrapper<>();
        usersLambdaQueryWrapper.eq(Users::getId, users.getId());
        usersLambdaQueryWrapper.select(Users::getId, Users::getUsername, Users::getSeedbonus);
        Users userInfo = usersMapper.selectOne(usersLambdaQueryWrapper);
        if (userInfo.getSeedbonus().compareTo(costMagicDecimal.multiply(new BigDecimal(size))) < 0) {
            return ResultVO.errorMsg("魔力不足,请多多挣魔力之后,再进行抽奖!");
        }
        LambdaUpdateWrapper<Users> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Users::getId, userInfo.getId()).set(Users::getSeedbonus,
                userInfo.getSeedbonus().subtract(costMagicDecimal.multiply(new BigDecimal(size))));
        usersMapper.update(null, updateWrapper);
        for (int i = 0; i < size; i++) {
            ResultVO<Object> resultVO = drawPrize();
            if (resultVO.getCode() == 0) {
                PluginsLuckyPrizeConfig data = (PluginsLuckyPrizeConfig) resultVO.getData();
                DrawStrategy strategy = drawStrategyFactory.getStrategy(data.getPrizeType());
                strategy.draw(users, data.getValue());
                // 记录抽奖记录
                log.info("用户{}抽奖，获得奖品{}", users.getUsername(), data.getName());
                PluginsLuckyDrawRecord record = new PluginsLuckyDrawRecord();
                record.setUserId(users.getId());
                record.setPrizeId(data.getId());
                record.setCostMagic(costMagicDecimal);
                record.setPrizeType(data.getPrizeType().getCode());
                record.setPrizeName(data.getPrizeType().getName());
                record.setPrizeValue(data.getValue());
                record.setUnitName(data.getPrizeType().getUnitName());
                pluginsLuckyDrawRecordService.save(record);
                list.add(record);
            }
        }
        return ResultVO.success(list);
    }


    public ResultVO<Object> getLotteryBasicInfo() {
        Users users = UserContext.get();
        LotteryBasicInfoVo lotteryBasicInfoVo = new LotteryBasicInfoVo();
        lotteryBasicInfoVo.setUserId(users.getId());
        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Users::getId, users.getId());
        Users userInfo = usersMapper.selectOne(queryWrapper);
        if (!ObjectUtils.isEmpty(userInfo)){
            lotteryBasicInfoVo.setSeedBonus(userInfo.getSeedbonus());
        }
        // 获取抽奖配置信息
        LambdaQueryWrapper<PluginsLuckyConfig> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<PluginsLuckyConfig> pluginsLuckyConfigs = pluginsLuckyConfigMapper.selectList(lambdaQueryWrapper);
        lambdaQueryWrapper.eq(PluginsLuckyConfig::getType, ConstantUtils.LUCKY_DRAW_CONFIG);
        if (CollectionUtils.isEmpty(pluginsLuckyConfigs)) {
            return ResultVO.errorMsg("未找到抽奖配置,请联系管理员配置抽奖信息!");
        }
        // 默认 2000魔力
        String costMagic = "2000";
        String discount = "1.00";
        for (PluginsLuckyConfig pluginsLuckyConfig : pluginsLuckyConfigs) {
            String name = pluginsLuckyConfig.getName();
            if (ConstantUtils.COST_MAGIC.equals(name)) {
                costMagic = pluginsLuckyConfig.getValue();
                lotteryBasicInfoVo.setCostMagic(new BigDecimal(costMagic));
            } else if (ConstantUtils.DISCOUNT.equals(name)) {
                discount = pluginsLuckyConfig.getValue();
                lotteryBasicInfoVo.setDiscount(new BigDecimal(discount).multiply(new BigDecimal("100")));
            }
        }
        return ResultVO.success(lotteryBasicInfoVo);
    }
}
