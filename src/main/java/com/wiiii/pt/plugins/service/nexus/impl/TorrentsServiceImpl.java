package com.wiiii.pt.plugins.service.nexus.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.common.constant.ConstantUtils;
import com.wiiii.pt.plugins.entity.nexus.Torrents;
import com.wiiii.pt.plugins.mapper.TorrentsMapper;
import com.wiiii.pt.plugins.service.nexus.IMessagesService;
import com.wiiii.pt.plugins.service.nexus.ITorrentsService;
import com.wiiii.pt.plugins.utils.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author wiiii
 * @since 2025-08-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TorrentsServiceImpl extends ServiceImpl<TorrentsMapper, Torrents> implements ITorrentsService {


    private final IMessagesService iMessagesService;

    @Override
    public void calculateTorrentsMoreThan24HNotSeed() {
        LambdaQueryWrapper<Torrents> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.lt(Torrents::getAdded, LocalDateTime.now().plusDays(-1))
                .eq(Torrents::getSeeders, 0)
                .eq(Torrents::getVisible, ConstantUtils.YES)
                .select(Torrents::getId, Torrents::getOwner, Torrents::getName, Torrents::getAdded);
        List<Torrents> torrents = this.baseMapper.selectList(queryWrapper);
        // 将列表按照用户统计出来,然后统一发送消息
        if (CollectionUtils.isEmpty(torrents)) {
            log.info("没有24小时内没有种子的种子");
            return;
        }
        Map<Long, List<Torrents>> torrentsByUser = torrents.stream()
                .collect(Collectors.groupingBy(Torrents::getOwner));
        for (Map.Entry<Long, List<Torrents>> entry : torrentsByUser.entrySet()) {
            Long userId = entry.getKey();
            List<Torrents> userTorrents = entry.getValue();
            // TODO: 实现发送消息的逻辑，比如调用消息服务或通知服务
            log.info("用户 {} 超过24小时内没有辅种的种子：{}", userId, userTorrents);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < userTorrents.size(); i++) {
                Torrents torrents1 = userTorrents.get(i);
                String name = torrents1.getName();
                Long id = torrents1.getId();
                long untiled = torrents1.getAdded().until(LocalDateTime.now(), ChronoUnit.HOURS);
                String msg = String.format("[*]%d、[url=/details.php?id=%d]%s[/url]，已断种超过[size=4][color=Red][b]%d[/size][/color][/b]小时；\r\n", i + 1, id, name, untiled);
                sb.append(msg);
            }
            String message = "你发布的种子如下:\r\n" + sb + "请及时辅种！未及时辅种，管理员视情况而定，可能会给予1-4周警告！请重视该信息！";
            log.info("发送消息给用户{}，消息：{}", userId, message);
            iMessagesService.seedMsgByAdmin(userId, "【断种提醒】", message);
        }
        log.info("消息发送完毕！：{}", DateUtil.getNowDateStr());

    }
}
