package com.drstrong.health.assistant.performance.workorder;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.complete.CompleteJudgeEventReq;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderProcessReq;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderProcessResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.drstrong.health.assistant.entity.EffectiveWork;
import com.drstrong.health.assistant.entity.WorkPoint;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.request.schedule.AddPointsByRecommendRequest;
import com.drstrong.health.assistant.model.response.PerformanceResponse;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.mq.service.SystemAlarmProducer;
import com.drstrong.health.assistant.performance.role.impl.ChatRecordPerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.TcccRecordPerformanceRole;
import com.drstrong.health.assistant.service.IEffectiveWorkService;
import com.drstrong.health.assistant.service.IWorkPointService;
import com.drstrong.health.common.constant.WorkOrderCompleteWayConstant;
import com.drstrong.health.common.enums.WorkOrderCenterEventTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType
 */
@Slf4j
@Component("BaseAbsWorkOrderPerformance")
public abstract class BaseAbsWorkOrderPerformance implements InitializingBean {
    @Resource
    protected IEffectiveWorkService effectiveWorkService;
    @Resource
    protected IWorkPointService workPointService;
    @Resource
    protected WorkOrderPointsNum workOrderPointsNum;
    @Resource
    protected WorkOrderEventParent workOrderEventParent;
    @Resource
    protected IWorkOrderCenterFeignClient workOrderCenterFeignClient;
    @Resource
    private SystemAlarmProducer systemAlarmProducer;
    @Resource
    RedisTemplate<String, Object> redisTemplate;
    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private ChatRecordPerformanceRole chatRecordPerformanceRole;
    @Resource
    private TcccRecordPerformanceRole tcccRecordPerformanceRole;

    @Value("${performance.lock.time:5}")
    private Long performanceLockTime;

    @Value("${old.effective.work.task.switch:false}")
    private Boolean oldEffectiveWorkTaskSwitch;

    public static final Integer IS_VALID_NO = 0;
    public static final Integer IS_VALID_YES = 1;


    /**
     * Maxwell监听获取的数据不存在用户中心ID，在此方法赋值
     */
    public void buildFishUcUserId(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        if (Objects.nonNull(workCompleteMsg.getUcCompleteDoctorAssistantId())) {
            return;
        }
        Assert.isFalse(Objects.isNull(info.getErpSn()), () -> new BusinessException("获取完成人信息失败"));
        DaDoctorAssistantVO daDoctorAssistantVO = workOrderEventParent.selectByErpId(info.getErpSn());
        if (Objects.isNull(daDoctorAssistantVO) || Objects.isNull(daDoctorAssistantVO.getUcUserId())) {
            throw new BusinessException("获取完成人信息失败");
        }
        workCompleteMsg.setUcCompleteDoctorAssistantId(daDoctorAssistantVO.getUcUserId());
    }

    /**
     * Maxwell监听获取的数据可能会获取到非手动完成工单，在这里进行判断
     */
    public boolean checkIsHandleFinish(HealthExtraInfo info) {
        return  Objects.equals(info.getCompleteWay(), WorkOrderCompleteWayConstant.COMPLETE_WAY_HANDLE);
    }

    /**
     * Maxwell监听获取的数据可能会获取到非完成工单，在这里进行判断（maxwell监听存在问题）
     */
    public boolean checkIsToFinish(WorkCompleteMsg workCompleteMsg) {
        return Objects.equals(workCompleteMsg.getState(), WorkOrderState.FINISHED.getCode());
    }

    /**
     * 赋值处理时间，工单机制优化后处理时间分为两种
     * 1、首次处理时间(从工单日志里捞取) 2、当次处理时间
     * 这里的逻辑是 首次的拿不到，就拿当次的
     */
    private void setTheDealTime(WorkCompleteMsg workCompleteMsg){
        QueryWorkOrderProcessReq queryReq = new QueryWorkOrderProcessReq();
        queryReq.setWorkorderId(workCompleteMsg.getId());
        queryReq.setProcessEventType(cn.strong.letao.work.order.constants.WorkOrderEventType.DEAL_EVENT.getCode());
        queryReq.setWorkorderType(WorkOrderType.DA_FOLLOW.getCode());
        List<WorkOrderProcessResp> workOrderProcessingLogRespDtoList = workOrderCenterFeignPlus.queryWorkOrderProcess(queryReq);
        // 筛选出operateAction为12的记录（没有维护常量），然后找出最早的operationTime
        Optional<LocalDateTime> earliestOperationTime = workOrderProcessingLogRespDtoList.stream()
                .filter(log -> log.getProcessEventType() != null && log.getProcessEventType().equals(cn.strong.letao.work.order.constants.WorkOrderEventType.DEAL_EVENT.getCode()))
                .map(WorkOrderProcessResp::getCreatedOn)
                .min(Comparator.naturalOrder());
        Optional<Date> earliestDate = earliestOperationTime.map(ldt ->
                Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant()));
        workCompleteMsg.setDealTime(earliestDate.orElse(workCompleteMsg.getDealTime()));
    }

    public void postWorkCompleteMsg(WorkCompleteMsg workCompleteMsg,HealthExtraInfo info){
        setTheDealTime(workCompleteMsg);
        buildFishUcUserId(workCompleteMsg, info);
    }

    public void doEffectiveAndPoint(WorkCompleteMsg workCompleteMsg) {
        HealthExtraInfo info = JSON.parseObject(workCompleteMsg.getExtraInfo(), HealthExtraInfo.class);
        if (!checkIsToFinish(workCompleteMsg)) {
            log.info("监听到非变更为完成的工单 workCompleteMsg:{}", workCompleteMsg);
            return;
        }
        if (!checkIsHandleFinish(info)) {
            log.info("监听到非手动完成的工单 workCompleteMsg:{}", workCompleteMsg);
            return;
        }
        postWorkCompleteMsg(workCompleteMsg,info);
        // 有效流程
        Boolean effective = doEffectiveWorkTask(workCompleteMsg, info);
        // 积分流程
        doWorkPointTask(workCompleteMsg,info,effective);
    }

    /**
     * 有效工单逻辑任务
     */
    public Boolean doEffectiveWorkTask(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        Boolean effective = false;
        try {
            // 判断当前是否为有效工单
            effective = this.isEffectiveWork(workCompleteMsg, info);
            if (Boolean.FALSE.equals(effective)) return false;
            // 插入有效工单表
            effectiveWorkService.updateEffectiveWork(workCompleteMsg, info, effective);
        } catch (Exception e) {
            log.error(":{} 有效工单计算失败 e:", workCompleteMsg.getId(), e);
            if (oldEffectiveWorkTaskSwitch) {
                systemAlarmProducer.sendSystemAlarm("工单ID:" + workCompleteMsg.getId() + "有效工单计算失败", "", e.toString(), 1);
            }
        }
        return effective;
    }


    /**
     * 工单积分逻辑任务
     */
    public void doWorkPointTask(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, Boolean effective) {
        String redisKey = RedisKeyGenerator.genPerformanceWorkOrderKey(workCompleteMsg.getId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "PERFORMANCE", performanceLockTime, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.warn("重复计算 workCompleteMsg:{}", JSONObject.toJSONString(workCompleteMsg));
            return;
        }
        try {
            // 2、判断当前是否为有效工单
            Integer points = this.getWorkOrderPoints(workCompleteMsg, info);
            log.info("工单id:{} 积分:{}", workCompleteMsg.getId(), points);
            if (points == 0) return;
            workPointService.updatePointsWithUpdateEffectiveWork(workCompleteMsg, info, effective, points);
            log.info("新增工单积分数据 工单id:{}", workCompleteMsg.getId());
        } catch (Exception e) {
            log.error(":{} 工单积分计算失败 e:", workCompleteMsg.getId(), e);
            if (oldEffectiveWorkTaskSwitch) {
                systemAlarmProducer.sendSystemAlarm("工单ID:" + workCompleteMsg.getId() + "工单积分计算失败", "", e.toString(), 1);
            }
        } finally {
            redisTemplate.delete(redisKey);
        }
    }



    /**
     * 是否为有效工单
     */
    public abstract Boolean isEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info);


    /**
     * 获取工单积分数
     */
    public abstract Integer getWorkOrderPoints(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info);


    /**
     * 首次线下处方的实现，现在不用了
     */
    @Deprecated
    public void addByRecommend(AddPointsByRecommendRequest request) {}



    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceContext.register("BaseAbsWorkOrderPerformance", this);
    }

    /**
     * 工作痕迹定义：健管在处理工单到完成工单时间段内，群聊或私聊中发送1条及以上话术 （不包含健管撤回消息）或 有通话记录且非主动挂断
     */
    protected boolean haveWorkRecord(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return
                chatRecordPerformanceRole.reachGoal(workCompleteMsg, info)
                        ||
                        tcccRecordPerformanceRole.reachGoal(workCompleteMsg, info);
    }

}
