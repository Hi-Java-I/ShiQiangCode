package com.drstrong.health.assistant.strategy.backlog.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.entity.BacklogEntity;
import com.drstrong.health.assistant.feign.ICureFeignClient;
import com.drstrong.health.assistant.strategy.BacklogGetuiPushHandler;
import com.drstrong.health.assistant.strategy.backlog.IBacklogStrategy;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * @author xushaohua
 * @since 2022/7/5
 * 线下预约挂号相关待办
 */
@Slf4j
@Component("BacklogCureReserveDoctor")
public class BacklogCureReserveImpl extends AbstractBacklogCommon implements IBacklogStrategy {

    @Autowired
    private ICureFeignClient cureFeignClient;

    @Resource
    private BacklogGetuiPushHandler backlogGetuiPushHandler;

    @Value("${da.work.order.reserve.switch}")
    private boolean reserveSwitch;

    @Override
    protected boolean support() {
        return this.reserveSwitch;
    }

    @Override
    @Transactional
    public Result<Void> handle(BacklogMqMsg request) {
        // 分情况处理  1：预约挂号成功 状态变成待确认  2：修改预约时间   3：取消预约   4：确认预约
        // 5：确认未就诊  6：确认已就诊  7：无需开方  8：开具处方
        switch (BacklogOperationEnum.getReserveOperationEnum(request.getBacklogOperation())) {
            case RESERVE_SUCCESS:
                handleReserveSuccess(request);
                break;
            case RESERVE_CONFIRM:
                handleReserveConfirm(request);
                break;
            case RESERVE_CANCEL:
                handleReserveCancel(request);
                break;
            case RESERVE_NOT_CONSULT:
                handleReserveNotConsult(request);
                break;
            case RESERVE_CONSULT:
                handleReserveConsult(request);
                break;
            case RESERVE_NOT_PRESCRIBE:
                handleReserveNotPrescribe(request);
                break;
            case RESERVE_PRESCRIBE:
                handleReservePrescribe(request);
                break;
            case RESERVE_MODIFY:
                handleReserveModify(request);
                break;
            default:
                log.error("BacklogCureReserveDoctor cureReserveHandle 未匹配到合适操作类型, request={}", request);
        }
        return Result.success();
    }

    /**
     * 线下挂号修改时间成功 状态变化：待确认 - 待确认
     *
     * @param request
     */
    private void handleReserveModify(BacklogMqMsg request) {
        // 防重  幂等性处理： 根据业务id和状态
        if (!super.handleRepeatable(request)) {
            log.warn("cureReserveHandle repeatable handleReserveModify, 数据已处理，不需要重复消费, request={}", request);
            return;
        }

        // 修改待开方的待办
        boolean result = backlogService.update(Wrappers.<BacklogEntity>lambdaUpdate()
                .eq(BacklogEntity::getBusinessId, request.getBusinessId())
                .eq(BacklogEntity::getBusinessType, request.getBusinessType())
                .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                .set(BacklogEntity::getExpiredTime, request.getExpiredTime())
                .set(BacklogEntity::getRemindTime, request.getRemindTime()));
        log.info("handleReserveModify update backlog result:{}", result);

    }

    /**
     * 线下挂号开具处方 状态变化：待开方 - 已完成 或者 待就诊 - 已完成
     *
     * @param request
     */
    private void handleReservePrescribe(BacklogMqMsg request) {
        // 防重  幂等性处理： 根据业务id和状态
        if (!super.handleRepeatable(request)) {
            log.warn("cureReserveHandle repeatable handleReservePrescribe, 数据已处理，不需要重复消费, request={}", request);
            return;
        }

        // 作废待开方的待办 同时 作废待就诊的待办  正常只会有一个成功
        boolean result = super.invalidBacklog(request.getBusinessId(),
                request.getBusinessType(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_PRESCRIBE);

        boolean result2 = super.invalidBacklog(request.getBusinessId(),
                request.getBusinessType(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONSULT);
        log.info("handleReservePrescribe invalid backlog result:{}", result || result2);
    }

    /**
     * 线下挂号无需开方 状态变化：待开方 - 已完成
     *
     * @param request
     */
    private void handleReserveNotPrescribe(BacklogMqMsg request) {
        // 防重  幂等性处理： 根据业务id和状态
        if (!super.handleRepeatable(request)) {
            log.warn("cureReserveHandle repeatable handleReserveNotPrescribe, 数据已处理，不需要重复消费, request={}", request);
            return;
        }

        // 作废待开方的待办
        boolean result = super.invalidBacklog(request.getBusinessId(),
                request.getBusinessType(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_PRESCRIBE);
        log.info("handleReserveNotPrescribe invalid backlog result:{}", result);

    }

    /**
     * 线下挂号确认已就诊  状态变化：待就诊 - 待开方
     *
     * @param request
     */
    private void handleReserveConsult(BacklogMqMsg request) {
        // 防重  幂等性处理： 根据业务id和状态
        if (!super.handleRepeatable(request)) {
            log.warn("cureReserveHandle repeatable handleReserveConsult, 数据已处理，不需要重复消费, request={}", request);
            return;
        }

        // 作废待就诊的待办
        boolean result = super.invalidBacklog(request.getBusinessId(),
                request.getBusinessType(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONSULT);
        log.info("handleReserveConsult invalid backlog result:{}", result);

        // 生成：预约挂号待开方  待办
        BacklogEntity backlog = BeanUtil.copyProperties(request, BacklogEntity.class);
        backlog.setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_PRESCRIBE);
        backlogService.save(backlog);
        backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(backlog.getId()), Boolean.FALSE);
    }

    /**
     * 线下挂号确认未就诊  状态变化：待就诊 - 已取消
     *
     * @param request
     */
    private void handleReserveNotConsult(BacklogMqMsg request) {
        // 防重  幂等性处理： 根据业务id和状态
        if (!super.handleRepeatable(request)) {
            log.warn("cureReserveHandle repeatable handleReserveNotConsult, 数据已处理，不需要重复消费, request={}", request);
            return;
        }

        // 作废待就诊的待办
        boolean result = super.invalidBacklog(request.getBusinessId(),
                request.getBusinessType(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONSULT);
        log.info("handleReserveNotConsult invalid backlog result:{}", result);
    }

    /**
     * 线下挂号取消预约单 状态变化：待确认 - 已取消
     *
     * @param request
     */
    private void handleReserveCancel(BacklogMqMsg request) {
        // 防重  幂等性处理： 根据业务id和状态
        if (!super.handleRepeatable(request)) {
            log.warn("cureReserveHandle repeatable handleReserveCancel, 数据已处理，不需要重复消费, request={}", request);
            return;
        }

        // 作废待确认的待办   根据businessId和业务类型即可
        boolean result = super.invalidBacklog(request.getBusinessId(),
                request.getBusinessType(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONFIRM);
        log.info("handleReserveCancel invalid backlog result:{}", result);

    }

    /**
     * 处理线下挂号确认预约  状态变化：待确认 - 待就诊
     *
     * @param request
     */
    private void handleReserveConfirm(BacklogMqMsg request) {
        // 防重  幂等性处理： 根据业务id和状态
        if (!super.handleRepeatable(request)) {
            log.warn("cureReserveHandle repeatable handleReserveConfirm, 数据已处理，不需要重复消费, request={}", request);
            return;
        }

        if (StringUtils.isEmpty(request.getOperationSecond())) {
            // 作废待确认的待办   根据businessId和业务类型即可
            boolean result = super.invalidBacklog(request.getBusinessId(),
                    request.getBusinessType(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONFIRM);
            log.info("handleReserveConfirm invalid backlog result:{}", result);
//            if (Objects.nonNull(request.getReserveState())
//                    && BacklogConstant.REVERSE_STATE_TO_CONSULT.equals(request.getReserveState())) {
//                // 传了复诊预约单状态，直接生成待就诊工单
//                BacklogEntity backlog = BeanUtil.copyProperties(request, BacklogEntity.class);
//                backlog.setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONSULT);
//                backlogService.save(backlog);
//                log.info("cureReserveHandle on right generate to consult backlog: success, id = {}", backlog.getId());
//            }
            return;
        }

        // 生成：预约挂号待就诊 待办  这一步要延迟到预约就诊当天早上7点生成   校验待就诊状态
        Result<Integer> result = cureFeignClient.getReserveState(request.getBusinessId());
        if (BacklogConstant.REVERSE_STATE_TO_CONSULT.equals(result.getData())) {
            // 确认状态依然是待就诊才生成待办
            BacklogEntity backlog = BeanUtil.copyProperties(request, BacklogEntity.class);
            backlog.setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONSULT);
            backlogService.save(backlog);
            backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(backlog.getId()), Boolean.FALSE);
            log.info("cureReserveHandle generate to consult backlog: success, id = {}", backlog.getId());
        } else {
            log.info("cureReserveHandle generate to consult backlog: failure, reserve state is not to consult(3),state={}", result.getData());
        }
    }

    /**
     * 处理预约挂号预约成功 状态变化：空 - 待确认
     *
     * @param request
     */
    private void handleReserveSuccess(BacklogMqMsg request) {
        // 防重  幂等性处理： 根据业务id和状态
        if (!super.handleRepeatable(request)) {
            log.warn("cureReserveHandle repeatable handleReserveSuccess, 数据已处理，不需要重复消费, request={}", request);
            return;
        }
        if (!reserveSwitch) {
            // 上线前不生成该工单
            log.warn("cureReserveHandle invalid. reserveSwitch is false.");
            return;
        }
        // 预约成功  生成： 预约挂号待确认 待办
        BacklogEntity backlog = BeanUtil.copyProperties(request, BacklogEntity.class);
        backlog.setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONFIRM);
        backlogService.save(backlog);
        backlogGetuiPushHandler.sendPushBacklogNoticeMq(Lists.newArrayList(backlog.getId()), Boolean.FALSE);
    }
}
