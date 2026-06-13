package com.drstrong.health.assistant.strategy.backlog.impl;

import com.drstrong.health.assistant.strategy.backlog.IBacklogStrategy;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component("DoctorBindBankCard")
public class BacklogDoctorBindBankCardImpl extends AbstractBacklogCommon implements IBacklogStrategy {

    @Value("${da.work.order.backlog.bankcard.switch}")
    private boolean on;

    @Override
    protected boolean support() {
        return this.on;
    }

    @Override
    @Transactional
    public Result<Void> handle(BacklogMqMsg request) {
        switch (BacklogOperationEnum.getReserveOperationEnum(request.getBacklogOperation())) {
            case DOCTOR_BIND_BANK_CARD_GENERATE:
                this.generateBacklog(request);
                break;
            case DOCTOR_BIND_BANK_CARD_CLOSE:
                this.invalidBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.DOCTOR_BIND_BANK_CARD.getValue());
                break;
            default:
                log.error("BacklogDoctorBindBankCard 未匹配到合适操作类型, request={}", request);
        }
        return Result.success();
    }

}
