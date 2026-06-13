package com.drstrong.health.assistant.strategy.backlog.impl;

import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.strategy.backlog.IBacklogStrategy;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Slf4j
@Component("BacklogPrePrescriptionWaitAudit")
public class BacklogPrePrescriptionWaitAuditImpl extends AbstractBacklogCommon implements IBacklogStrategy {

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Override
    protected boolean support() {
        return Boolean.TRUE;
    }

    @Override
    @Transactional
    public Result<Void> handle(BacklogMqMsg request) {
        switch (BacklogOperationEnum.getReserveOperationEnum(request.getBacklogOperation())) {
            case PRE_PRESCRIPTION_WAIT_AUDIT_GENERATE:
                this.generateBacklog(request);
                break;
            case PRE_PRESCRIPTION_WAIT_AUDIT_GENERATE_AS_DONE:
                // 生成已完成的预病历待办，先生成待办，在修改状态为已完成，全部复用之前的方法。另外这里不推送个推消息，复用之前的设置，将IsAutoRequire设置为true
                request.setIsAutoRequire(Boolean.TRUE);
                this.generateBacklog(request);
                this.invalidBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue());
                break;
            case PRE_PRESCRIPTION_WAIT_AUDIT_CLOSE:
                this.invalidBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue());
                break;
            case PRE_PRESCRIPTION_WAIT_AUDIT_INVALID:
                this.expireBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue());
                //失效预病历
                recomFeignPlus.loseEfficacyAdvanceMedicalRecordById(request.getBusinessId());
                break;
            default:
                log.error("BacklogPrePrescriptionWaitAudit 未匹配到合适操作类型, request={}", request);
        }
        return Result.success();
    }

}
