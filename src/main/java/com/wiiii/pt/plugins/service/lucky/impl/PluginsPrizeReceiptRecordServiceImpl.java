package com.wiiii.pt.plugins.service.lucky.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.constant.ConstantUtils;
import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyConfig;
import com.wiiii.pt.plugins.entity.lucky.PluginsPrizeReceiptRecord;
import com.wiiii.pt.plugins.entity.nexus.Messages;
import com.wiiii.pt.plugins.entity.nexus.vo.PluginsPrizeReceiptRecordVo;
import com.wiiii.pt.plugins.mapper.MessagesMapper;
import com.wiiii.pt.plugins.mapper.PluginsLuckyConfigMapper;
import com.wiiii.pt.plugins.mapper.PluginsPrizeReceiptRecordMapper;
import com.wiiii.pt.plugins.mapper.UsersMapper;
import com.wiiii.pt.plugins.service.lucky.IPluginsPrizeReceiptRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.utils.DateUtil;
import com.wiiii.pt.plugins.utils.RedisUtil;
import com.wiiii.pt.plugins.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 奖品领取记录表 服务实现类
 * </p>
 *
 * @author wiiii
 * @since 2025-07-02
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PluginsPrizeReceiptRecordServiceImpl extends ServiceImpl<PluginsPrizeReceiptRecordMapper, PluginsPrizeReceiptRecord> implements IPluginsPrizeReceiptRecordService {

    private final RedisUtil redisUtil;

    private final PluginsLuckyConfigMapper pluginsLuckyConfigMapper;

    private final UsersMapper usersMapper;

    private final MessagesMapper messagesMapper;

    @Override
    public ResultVO<String> getReward() {
        Users user = UserContext.get();
        Long id = user.getId();
        if (redisUtil.hasKey(ConstantUtils.FIRST_REGIST + ConstantUtils.MAO_HAO + id)) {
            return ResultVO.errorMsg("注册就送100抽,您已领取过该奖品!");
        } else {
            LambdaQueryWrapper<PluginsPrizeReceiptRecord> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(PluginsPrizeReceiptRecord::getUserId, id)
                    .eq(PluginsPrizeReceiptRecord::getPrizeType, ConstantUtils.FIRST_REGIST);
            PluginsPrizeReceiptRecord record = baseMapper.selectOne(queryWrapper);
            if (record != null) {
                redisUtil.set(ConstantUtils.FIRST_REGIST + ConstantUtils.MAO_HAO + id, "1");
                return ResultVO.errorMsg("注册就送100抽,您已领取过该奖品!");
            } else {
                record = new PluginsPrizeReceiptRecord();
                record.setPrizeType(ConstantUtils.FIRST_REGIST);
                record.setUserId(id);
                ResultVO<String> add = add(record);
                redisUtil.set(ConstantUtils.FIRST_REGIST + ConstantUtils.MAO_HAO + id, "1");
                return add;
            }

        }
    }

    @Override
    public ResultVO<String> add(PluginsPrizeReceiptRecord record) {
        if (record == null) {
            return ResultVO.errorMsg("参数错误");
        }
        String prizeType = record.getPrizeType();
        LocalDateTime now = LocalDateTime.now();
        record.setWinningTime(now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        record.setReceiptTime(now);
        if (ConstantUtils.FIRST_REGIST.equals(prizeType)) {
            record.setPrizeName(PrizeTypeEnum.MAGIC_VALUE.getCode());
            LambdaQueryWrapper<PluginsLuckyConfig> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(PluginsLuckyConfig::getType, ConstantUtils.LUCKY_DRAW_CONFIG)
                    .eq(PluginsLuckyConfig::getName, ConstantUtils.COST_MAGIC);
            PluginsLuckyConfig pluginsLuckyConfig = pluginsLuckyConfigMapper.selectOne(lambdaQueryWrapper);
            String prizeValue = "200000";
            if (!ObjectUtils.isEmpty(pluginsLuckyConfig)) {
                prizeValue = pluginsLuckyConfig.getValue() + "00";
                // 更新魔力
            }
            record.setPrizeValue(prizeValue);
            record.setPrizeMsg("恭喜您，获得首次注册奖励： " + prizeValue + "个魔力值");
            record.setWinner(1);
            LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Users::getId, record.getUserId());
            queryWrapper.select(Users::getId, Users::getSeedbonus);
            Users one = usersMapper.selectOne(queryWrapper);
            // 更新用户魔力值到数据库
            LambdaUpdateWrapper<Users> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Users::getId, one.getId())
                    .set(Users::getSeedbonus, one.getSeedbonus().add(new BigDecimal(prizeValue)));
            int update = usersMapper.update(updateWrapper);
            if (update > 0) {
                log.info("用户{}首次注册，获得魔力值{}个,更新成功", one.getId(), prizeValue);
                int insert = baseMapper.insert(record);
                if (insert > 0) {
                    // 发送消息给用户
                    Messages message = new Messages();
                    message.setSender(0L);
                    message.setReceiver(one.getId());
                    message.setSubject("首次注册奖励");
                    message.setMsg(record.getPrizeMsg());
                    message.setUnread(ConstantUtils.YES);
                    message.setLocation(1);
                    message.setSaved(ConstantUtils.NO);
                    message.setAdded(now);
                    messagesMapper.insert(message);
                    redisUtil.set(ConstantUtils.FIRST_REGIST + ConstantUtils.MAO_HAO + one.getId(), "1");
                    return ResultVO.successMsg("恭喜您，获得奖品：" + prizeValue + "个魔力值");
                } else {
                    return ResultVO.errorMsg("添加失败");
                }
            } else {
                log.info("用户{}首次注册，获得魔力值{}个,更新失败", one.getId(), prizeValue);
            }

        }
        return ResultVO.success("添加成功");
    }

    @Override
    public ResultVO<String> join() {
        Users user = UserContext.get();
        Long id = user.getId();
        // 当前时间
        String format = DateUtil.getNowDateStr();
        if (redisUtil.hasKey(ConstantUtils.LUCKY_EVERY_DAY + ConstantUtils.MAO_HAO + format + ConstantUtils.MAO_HAO + id)) {
            return ResultVO.errorMsg("您已参与过日期:{}的抽奖活动!", format);
        } else {
            log.info("用户{}参与抽奖活动, 时间:{}", id, format);
            LambdaQueryWrapper<PluginsPrizeReceiptRecord> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(PluginsPrizeReceiptRecord::getUserId, id)
                    .eq(PluginsPrizeReceiptRecord::getPrizeType, ConstantUtils.LUCKY_EVERY_DAY)
                    .eq(PluginsPrizeReceiptRecord::getWinningTime, format);
            PluginsPrizeReceiptRecord record = baseMapper.selectOne(queryWrapper);
            if (record != null) {
                redisUtil.set(ConstantUtils.LUCKY_EVERY_DAY + ConstantUtils.MAO_HAO + format + ConstantUtils.MAO_HAO + id, "1", 86400);
                return ResultVO.errorMsg("您已参与过日期:{}的抽奖活动!", format);
            } else {
                record = new PluginsPrizeReceiptRecord();
                record.setPrizeType(ConstantUtils.LUCKY_EVERY_DAY);
                record.setUserId(id);
                record.setWinningTime(format);
                // 设置为开奖中
                record.setWinner(2);
                int insert = baseMapper.insert(record);
                if (insert > 0) {
                    redisUtil.set(ConstantUtils.LUCKY_EVERY_DAY + ConstantUtils.MAO_HAO + format + ConstantUtils.MAO_HAO + id, "1", 86400);
                    String key = ConstantUtils.LUCKY_EVERY_DAY_COUNT + ConstantUtils.MAO_HAO + format;
                    Integer value = 0;
                    if (redisUtil.hasKey(key)) {
                        value = (Integer) redisUtil.get(key);
                    }
                    redisUtil.set(key, value + 1);
                    redisUtil.setExpireAtMidnight(key, value + 1);
                    return ResultVO.successMsg("参与成功");
                } else {
                    return ResultVO.errorMsg("参与失败");
                }
            }
        }
    }

    @Override
    public ResultVO<IPage<PluginsPrizeReceiptRecordVo>> getRecordsByPage(PageReq<PluginsPrizeReceiptRecordVo> pageReq) {
        Users user = UserContext.get();
        // 构建分页对象
        Page<PluginsPrizeReceiptRecord> page = new Page<>(pageReq.getPageNum(), pageReq.getPageSize());

        // 查询数据（可加查询条件）
        LambdaQueryWrapper<PluginsPrizeReceiptRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PluginsPrizeReceiptRecord::getUserId, user.getId())
                .orderByDesc(PluginsPrizeReceiptRecord::getCreateTime);

        // 执行分页查询
        Page<PluginsPrizeReceiptRecord> recordPage = this.page(page, wrapper);

        // 转换为 VO 分页对象
        Page<PluginsPrizeReceiptRecordVo> voPage = (Page<PluginsPrizeReceiptRecordVo>) recordPage.convert(record -> {
            PluginsPrizeReceiptRecordVo vo = new PluginsPrizeReceiptRecordVo();
            // 逐个赋值字段（或使用 BeanUtils.copyProperties 等工具类）
            BeanUtils.copyProperties(record, vo);
            // 其他字段...
            return vo;
        });
        return ResultVO.success(voPage);
    }

    @Override
    public void calculateEveryDayPrizeReceiptRecord() {
        LocalDateTime now = LocalDateTime.now();
        log.info("开始计算每日奖品领取记录,{}", now);
        String format = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LambdaQueryWrapper<PluginsPrizeReceiptRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PluginsPrizeReceiptRecord::getPrizeType, ConstantUtils.LUCKY_EVERY_DAY)
                .eq(PluginsPrizeReceiptRecord::getWinningTime, format);
        List<PluginsPrizeReceiptRecord> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            log.info("当前时间:{}没有人参与抽奖", format);
            return;
        }
        // 获取所有奖品
        LambdaQueryWrapper<PluginsLuckyConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PluginsLuckyConfig::getType, ConstantUtils.LUCKY_EVERY_DAY)
                .eq(PluginsLuckyConfig::getIsDeleted, 0);
        List<PluginsLuckyConfig> luckyConfigList = pluginsLuckyConfigMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(luckyConfigList)) {
            log.info("未找到奖品配置");
            return;
        }
        // 获奖总人数
        Integer total = luckyConfigList.stream().map(x -> Integer.parseInt(x.getDesc().split(",")[1])).reduce(0, Integer::sum);

        Collections.shuffle(list);

        List<PluginsPrizeReceiptRecord> winners = list.subList(0, Math.min(total, list.size()));
        if (CollectionUtils.isEmpty(winners)) {
            log.info("中奖人数为空");
            return;
        } else {
            log.info("中奖名单:{}", JSONUtil.toJsonStr(winners));
        }

        int currentIndex = 0;
        // 中奖名单
        List<Long> ids = new ArrayList<>();
        for (PluginsLuckyConfig config : luckyConfigList) {
            String prizeName = config.getName();
            String prizeValue = config.getValue();
            String desc = config.getDesc();
            String[] split = desc.split(",");
            String prizeLevel = split[0];
            int maxWinners = Integer.parseInt(split[1]);
            // 分配奖品给 winners 中的 [currentIndex, currentIndex + maxWinners) 区间
            for (int i = 0; i < maxWinners && currentIndex < winners.size(); i++, currentIndex++) {
                PluginsPrizeReceiptRecord winner = winners.get(currentIndex);
                ids.add(winner.getUserId());
                // 更新中奖记录
                winner.setWinner(1);
                winner.setPrizeValue(prizeValue);
                winner.setPrizeName(prizeName); // 类型可选填
                winner.setReceiptTime(now);
                String prizeMsg = "";
                if ("01".equals(prizeName)) { // 魔力值
                    prizeMsg = String.format("恭喜您，%s中奖了！%s：%s魔力值", format, prizeLevel, prizeValue);
                    winner.setPrizeMsg(prizeMsg);
                } else if ("02".equals(prizeName)) { // 上传量
                    prizeMsg = String.format("恭喜您，%s中奖了！%s：%sGB上传量", format, prizeLevel, prizeValue);
                    winner.setPrizeMsg(prizeMsg);
                }
                // 更新数据库
                baseMapper.updateById(winner);

                // 更新用户数据（魔力值或上传量）
                Users user = usersMapper.selectById(winner.getUserId());
                if (user != null) {
                    LambdaUpdateWrapper<Users> updateWrapper = new LambdaUpdateWrapper<>();
                    if ("01".equals(prizeName)) { // 魔力值
                        updateWrapper.eq(Users::getId, user.getId())
                                .set(Users::getSeedbonus, user.getSeedbonus().add(new BigDecimal(prizeValue)));
                    } else if ("02".equals(prizeName)) { // 上传量
                        updateWrapper.eq(Users::getId, user.getId())
                                .set(Users::getUploaded, user.getUploaded().add(new BigDecimal(prizeValue).multiply(ConstantUtils.ONE_GB)));
                    }
                    usersMapper.update(updateWrapper);
                    // 发送系统消息
                    Messages message = new Messages();
                    message.setSender(0L);
                    message.setReceiver(user.getId());
                    message.setSubject("每日抽奖");
                    message.setMsg(prizeMsg);
                    message.setUnread(ConstantUtils.YES);
                    message.setLocation(1);
                    message.setSaved(ConstantUtils.NO);
                    message.setAdded(now);
                    messagesMapper.insert(message);
                    log.info("用户 {} 中奖，获得 {}", user.getId(), prizeValue);
                }
            }
        }
        // 更新未中奖名单
        LambdaUpdateWrapper<PluginsPrizeReceiptRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(PluginsPrizeReceiptRecord::getWinner, 0)
                .set(PluginsPrizeReceiptRecord::getUpdateTime,  now)
                .eq(PluginsPrizeReceiptRecord::getWinningTime, format)
                .eq(PluginsPrizeReceiptRecord::getPrizeType, ConstantUtils.LUCKY_EVERY_DAY)
                .eq(PluginsPrizeReceiptRecord::getWinner, 2);
        int update = baseMapper.update(null, updateWrapper);
        log.info("未中奖人数:{}", update);

    }


    @Override
    public ResultVO<Integer> getCountJoin() {
        String nowDateStr = DateUtil.getNowDateStr();
        // 将数据存入到redis中
        String key = ConstantUtils.LUCKY_EVERY_DAY_COUNT + ConstantUtils.MAO_HAO + nowDateStr;
        int count = 0;
        if (redisUtil.hasKey(key)) {
            count = (Integer) redisUtil.get(key);
        } else {
            LambdaQueryWrapper<PluginsPrizeReceiptRecord> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(PluginsPrizeReceiptRecord::getPrizeType, ConstantUtils.LUCKY_EVERY_DAY)
                    .eq(PluginsPrizeReceiptRecord::getWinner, 2)
                    .eq(PluginsPrizeReceiptRecord::getWinningTime, nowDateStr);
            count = Math.toIntExact(baseMapper.selectCount(queryWrapper));
            redisUtil.set(key, count);
        }
        redisUtil.setExpireAtMidnight(key, count);
        return ResultVO.success(count);
    }
}
