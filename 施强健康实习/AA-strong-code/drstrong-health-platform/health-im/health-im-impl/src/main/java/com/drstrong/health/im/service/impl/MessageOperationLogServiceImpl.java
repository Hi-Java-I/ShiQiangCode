package com.drstrong.health.im.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.im.entity.MessageOperationLog;
import com.drstrong.health.im.mapper.MessageOperationLogMapper;
import com.drstrong.health.im.service.IMessageOperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class MessageOperationLogServiceImpl extends ServiceImpl<MessageOperationLogMapper, MessageOperationLog>
    implements IMessageOperationLogService {

    @Override
    public MessageOperationLog getUniqMessageOperationLog(Long msgId, Long ucUserId, Integer role) {
        if (msgId == null || ucUserId == null || role == null) {
            return null;
        }
        return this.getOne(Wrappers.<MessageOperationLog>lambdaQuery()
                .eq(MessageOperationLog::getMsgId, msgId)
                .eq(MessageOperationLog::getOperatorId, ucUserId)
                .eq(MessageOperationLog::getOperatorRole, role)
                .last("limit 1")
        );
    }

    @Override
    public List<MessageOperationLog> listByMsgId(Long msgId) {
        if (msgId == null) {
            return null;
        }
        return this.list(Wrappers.<MessageOperationLog>lambdaQuery().eq(MessageOperationLog::getMsgId, msgId));
    }

}