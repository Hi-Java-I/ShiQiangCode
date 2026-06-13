package com.drstrong.health.assistant.strategy.backlog.impl;

import com.drstrong.health.assistant.strategy.backlog.IBacklogStrategy;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * @Author Zan
 * @Create 2025/11/12 10:52
 * @ClassName: BacklogPhoneConsultationWaitAuditImpl
 * @Description : 电话咨询待办处理实现类
 */
@Component("BacklogPhoneConsultationWaitAudit")
@Slf4j
public class BacklogPhoneConsultationWaitAuditImpl extends AbstractBacklogCommon implements IBacklogStrategy {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    protected boolean support() {
        return Boolean.TRUE;
    }

    @Override
    @Transactional
    public Result<Void> handle(BacklogMqMsg request) {
        switch (BacklogOperationEnum.getReserveOperationEnum(request.getBacklogOperation())) {
            case PHONE_CONSULTATION_WAIT_AUDIT_GENERATE:
                this.generateBacklog(request);
                break;
            case PHONE_CONSULTATION_WAIT_AUDIT_COMPLETE:
                // 特殊逻辑，保存一下remark，待办完成，会存储对应的确认时间，后续个推需要
                String completePhoneConsultBacklog = RedisKeyGenerator.getCompletePhoneConsultBacklog(String.valueOf(request.getBusinessId()));
                redisTemplate.opsForValue().set(completePhoneConsultBacklog, request.getRemark());
                redisTemplate.expire(completePhoneConsultBacklog, 5, TimeUnit.MINUTES); // 5分钟过期

                this.invalidBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue());
                break;
            case PHONE_CONSULTATION_WAIT_AUDIT_INVALID:
                this.expireBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue());
                break;
            default:
                log.error("BacklogPhoneConsultationWaitAudit 未匹配到合适操作类型, request={}", request);
        }
        return Result.success();
    }
}
