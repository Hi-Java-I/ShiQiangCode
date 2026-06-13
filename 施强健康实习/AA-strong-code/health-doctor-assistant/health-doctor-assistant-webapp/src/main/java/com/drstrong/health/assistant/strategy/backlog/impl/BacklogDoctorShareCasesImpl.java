package com.drstrong.health.assistant.strategy.backlog.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.entity.BacklogEntity;
import com.drstrong.health.assistant.strategy.BacklogGetuiPushHandler;
import com.drstrong.health.assistant.strategy.backlog.IBacklogStrategy;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Slf4j
@Component("BacklogDoctorShareCases")
public class BacklogDoctorShareCasesImpl extends AbstractBacklogCommon implements IBacklogStrategy {

    @Resource
    private BacklogGetuiPushHandler backlogGetuiPushHandler;

    @Value("${da.work.order.backlog.share.cases.switch:true}")
    private boolean on;

    @Override
    protected boolean support() {
        return this.on;
    }

    @Override
    @Transactional
    public Result<Void> handle(BacklogMqMsg request) {
        switch (BacklogOperationEnum.getReserveOperationEnum(request.getBacklogOperation())) {
            case DOCTOR_SHARE_CASES_GENERATE:
                this.generateBacklogDoctorShareCases(request);
                break;
            case DOCTOR_SHARE_CASES_CLOSE:
                this.invalidBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.DOCTOR_SHARE_CASES.getValue());
                break;
            case DOCTOR_SHARE_CASES_INVALID:
                this.expireBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.DOCTOR_SHARE_CASES.getValue());
                break;
            default:
                log.error("BacklogDoctorShareCases 未匹配到合适操作类型, request={}", request);
        }
        return Result.success();
    }

    private boolean generateBacklogDoctorShareCases(BacklogMqMsg request) {
        if (!handleRepeatable(request)) {
            log.error("重复请求");
            return false;
        }
        if (!support()) {
            log.error("暂不支持生成此类型待办, businessType={}", request.getBusinessType());
            return false;
        }
        // 防止重复消费
        int count = backlogService.count(Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getBusinessType, request.getBusinessType())
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .eq(BacklogEntity::getBusinessId, request.getBusinessId())
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue()));
        if (count > 0) {
            log.warn("已处理该请求，不需要重复处理：request={}", request);
            return false;
        }

        BacklogEntity backlogEntity = new BacklogEntity();
        BeanUtils.copyProperties(request, backlogEntity);
        backlogService.save(backlogEntity);
        backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(backlogEntity.getId()), Boolean.FALSE);
        return Boolean.TRUE;
    }

}
