package com.wiiii.pt.plugins.service.nexus;

import com.wiiii.pt.plugins.entity.nexus.Messages;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author wiiii
 * @since 2025-07-02
 */
public interface IMessagesService extends IService<Messages> {

    int seedMsgByAdmin(Long receiver, String subject, String message);

}
