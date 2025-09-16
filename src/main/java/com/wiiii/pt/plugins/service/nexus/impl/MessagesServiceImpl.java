package com.wiiii.pt.plugins.service.nexus.impl;

import com.wiiii.pt.plugins.common.constant.ConstantUtils;
import com.wiiii.pt.plugins.entity.nexus.Messages;
import com.wiiii.pt.plugins.mapper.MessagesMapper;
import com.wiiii.pt.plugins.service.nexus.IMessagesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author wiiii
 * @since 2025-07-02
 */
@Service
public class MessagesServiceImpl extends ServiceImpl<MessagesMapper, Messages> implements IMessagesService {

    /**
     * @description:
     * @author wiiii
     * @date 2025/8/17 23:04
     * @version 1.0
     */
    @Override
    public int seedMsgByAdmin(Long receiver, String subject, String message) {
        return seedMsg(0L, receiver, subject, message);
    }

    public int seedMsg(Long sender, Long receiver, String subject, String message) {
        Messages messages = new Messages();
        messages.setReceiver(receiver);
        messages.setMsg(message);
        messages.setSender(sender);
        messages.setSubject(subject);
        LocalDateTime now = LocalDateTime.now();
        messages.setAdded(now);
        messages.setUnread(ConstantUtils.YES);
        messages.setLocation(1);
        messages.setSaved(ConstantUtils.NO);
        messages.setAdded(now);
        return this.baseMapper.insert(messages);
    }

}
