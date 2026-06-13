package com.drstrong.health.assistant.strategy.backlog.impl;

import com.drstrong.health.assistant.strategy.backlog.IBacklogStrategy;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author huangpeng
 * @description 问诊中待回复待办
 * @since 2025/5/14
 */
@Slf4j
@Component("BacklogUnderConsultationWaitForReply")
public class BacklogUnderConsultationWaitForReplyImpl extends AbstractBacklogCommon implements IBacklogStrategy {

    @Override
    protected boolean support() {
        return Boolean.TRUE;
    }

    @Override
    public Result<Void> handle(BacklogMqMsg request) {
        switch (BacklogOperationEnum.getReserveOperationEnum(request.getBacklogOperation())) {
            case UNDER_CONSULTATION_WAIT_FOR_REPLY_CREATE:
                this.generateBacklog(request);
                break;
            case UNDER_CONSULTATION_WAIT_FOR_REPLY_COMPLETE:
                this.invalidBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue());
                break;
            case UNDER_CONSULTATION_WAIT_FOR_REPLY_EXPIRE:
                this.expireBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue());
                break;
            default:
                log.error("BacklogUnderConsultationWaitForReply 未匹配到合适操作类型,request={}", request);
        }
        return Result.success();
    }
}
