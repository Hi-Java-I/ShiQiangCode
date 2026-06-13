package com.drstrong.health.assistant.strategy.backlog.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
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
import java.util.List;

@Slf4j
@Component("DoctorConfirmRelativityCardAgreement")
public class BacklogDoctorRelativityCardAgreementImpl extends AbstractBacklogCommon implements IBacklogStrategy {

    @Value("${da.work.order.backlog.settlementAgreement.switch}")
    private boolean on;

    @Resource
    private BacklogGetuiPushHandler backlogGetuiPushHandler;

    @Override
    protected boolean support() {
        return this.on;
    }

    @Override
    @Transactional
    public Result<Void> handle(BacklogMqMsg request) {
        switch (BacklogOperationEnum.getReserveOperationEnum(request.getBacklogOperation())) {
            case DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT_GENERATE:
                this.generateBacklogForRelativityCard(request);
                break;
            case DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT_CLOSE:
                this.invalidBacklogByBusinessIdAndType(request.getBusinessId(), BacklogBusinessTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue());
                break;
            case DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT_REPEAL:
                this.repealGenerateBacklogForRelativityCard(request.getBusinessId(), BacklogBusinessTypeEnum.DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT.getValue());
                break;
            default:
                log.error("DoctorConfirmRelativityCardAgreement 未匹配到合适操作类型, request={}", request);
        }
        return Result.success();
    }

    private boolean generateBacklogForRelativityCard(BacklogMqMsg request) {
        if (!handleRepeatable(request)) {
            log.error("重复请求");
            return false;
        }
        if (!support()) {
            log.error("暂不支持生成此类型待办, businessType={}", request.getBusinessType());
            return false;
        }
        //作废代办
        repealGenerateBacklogForRelativityCard(request.getBusinessId(),request.getBusinessType());

        BacklogEntity backlogEntity = new BacklogEntity();
        BeanUtils.copyProperties(request, backlogEntity);
        backlogService.save(backlogEntity);
        backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(backlogEntity.getId()), Boolean.FALSE);
        return Boolean.TRUE;
    }

    private void repealGenerateBacklogForRelativityCard(Long businessId, Integer businessType){
        List<BacklogEntity> list = backlogService.list(Wrappers.<BacklogEntity>lambdaQuery()
                .eq(BacklogEntity::getBusinessType, businessType)
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .eq(BacklogEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                .eq(BacklogEntity::getBusinessId, businessId));
        if (CollectionUtils.isNotEmpty(list)) {
            log.info("已存在亲属卡协议代办，自动作废-->{}", list.toString());
            for (BacklogEntity backlogEntity : list) {
                backlogService.removeById(backlogEntity.getId());
            }
        } else {
            log.info("未存在亲属卡协议代办");
        }
    }



}
