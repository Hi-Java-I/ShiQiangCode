package com.drstrong.health.im.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.im.entity.MessageOperationLog;

import java.util.List;

public interface IMessageOperationLogService extends IService<MessageOperationLog> {

    /**
     * 获取用户操作记录
     */
    MessageOperationLog getUniqMessageOperationLog(Long msgId, Long ucUserId, Integer role);

    /**
     * 根据msgId查询
     */
    List<MessageOperationLog> listByMsgId(Long msgId);
}