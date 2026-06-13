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
@Component("BacklogPrescriptionAudit")
public class BacklogPrescriptionAuditConsultImpl extends AbstractBacklogCommon implements IBacklogStrategy {

    @Override
    protected boolean support() {
        return Boolean.TRUE;
    }

    @Override
    @Transactional
    public Result<Void> handle(BacklogMqMsg request) {
        switch (BacklogOperationEnum.getReserveOperationEnum(request.getBacklogOperation())) {
            case PRESCRIPTION_AUDIT_GENERATE:
                this.generateBacklog(request);
                break;
            case PRESCRIPTION_AUDIT_CLOSE:
                this.invalidBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.PRESCRIPTION_AUDIT.getValue());
                break;
            case PRESCRIPTION_AUDIT_INVALID:
                this.invalidBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.PRESCRIPTION_AUDIT.getValue());
                break;
            default:
                log.error("BacklogPrescriptionAudit 未匹配到合适操作类型, request={}", request);
        }
        return Result.success();
    }

}
