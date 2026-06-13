package com.drstrong.health.assistant.strategy.backlog.impl;

import com.drstrong.health.assistant.strategy.backlog.IBacklogStrategy;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component("BacklogThirdPartyHealthTask")
public class BacklogThirdPartyHealthTaskImpl extends AbstractBacklogCommon implements IBacklogStrategy {

    @Override
    protected boolean support() {
        return Boolean.TRUE;
    }

    @Override
    @Transactional
    public Result<Void> handle(BacklogMqMsg request) {
        switch (BacklogOperationEnum.getReserveOperationEnum(request.getBacklogOperation())) {
            case THIRD_PARTY_HEALTH_TASK_GENERATE:
                this.generateBacklog(request);
                break;
            case THIRD_PARTY_HEALTH_TASK_CLOSE:
                // 目前暂且用不到（要区分三方，暂不处理）
                break;
            case THIRD_PARTY_HEALTH_TASK_INVALID:
                // 目前暂且用不到（要区分三方，暂不处理）
                break;
            default:
                log.error("BacklogThirdPartyHealthTask 未匹配到合适操作类型, request={}", request);
        }
        return Result.success();
    }

}
