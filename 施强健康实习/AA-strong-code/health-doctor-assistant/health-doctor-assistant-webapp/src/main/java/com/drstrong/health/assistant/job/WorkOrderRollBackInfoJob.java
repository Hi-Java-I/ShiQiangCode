package com.drstrong.health.assistant.job;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.bo.WorkOrderRollBackInfoBO;
import com.drstrong.health.assistant.constants.RedisConstant;
import com.drstrong.health.assistant.feign.pro.LeTaoOrgCenterFeignPlus;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.common.enums.WorkOrderStateTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.workOrder.base.RollbackDoingWorkOrderMqMsg;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 工单回滚信息查询job
 *
 * @Author ：leonis wu
 * @Date ： Created in 16:02 2024/8/25
 * @Description： 工单回滚信息查询job，每分钟查询一次健管下面的所有工单回滚时间，如果接近临回滚时间，发送延时任务
 * @Modified By：
 */
@Component
@Slf4j
public class WorkOrderRollBackInfoJob {

    @Resource
    private IWorkOrderService workOrderService;

    @Resource
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Resource
    private LeTaoOrgCenterFeignPlus leTaoOrgCenterFeignPlus;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource(name = "genericRedisTemplate")
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Value("${rollback.doing.workorder.delay.seconds:10800}")
    private Long rollbackDoingWorkorderDelaySeconds;

    @Value("${doctor.assistant.auto.rollback.timeout:1800}")
    private Integer rollbackTimeOut;

    @Value("${rocketmq.doctor.assistant.rollback.doing.workorder.topic}")
    private String rollbackDoingWorkorderTopic;

    @Value("${doctor.assistant.auto.rest.triggerTime:3600}")
    private Integer autoRestTriggerTime;


    @XxlJob("workOrderRollBackInfo")
    public void handleWorkOrderRollBackInfo() {
        log.info("workOrderRollBackInfo job start");
        Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectAllNotDel();
        if (!result.isSuccess()) {
            log.error("查询全部医助信息失败，message:{}", result.getMsg());
            return;
        }

        if (CollUtil.isNotEmpty(result.getData())) {
            result.getData().forEach(da -> {
                try {
                    Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(da.getErpId());
                    QueryWorkOrderListReq req = new QueryWorkOrderListReq();
                    req.setState(WorkOrderStateTypeEnum.DOING.getCode());
                    req.setBelongUserId(letaoUserId);
                    List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
                    workOrderInfoRespList.forEach(workOrderInfoResp -> {
                        WorkOrderInfoRespDto workOrderInfoRespDto = BeanUtil.copyProperties(workOrderInfoResp, WorkOrderInfoRespDto.class);
                        LocalDateTime recentCommunicateTime = workOrderService.getRecentCommunicateTime(workOrderInfoRespDto, Boolean.TRUE);
                        String daWorkRollbackInfoKey = RedisConstant.getDaWorkRollbackInfoKey(da.getErpId(), workOrderInfoResp.getId());
                        Object value = redisTemplate.opsForValue().get(daWorkRollbackInfoKey);
                        // 如果没取到这个缓存，则创建缓存，并且发送延时任务
                        if (value == null) {
                            LocalDateTime lastDealTime = workOrderInfoResp.getDealTime().isBefore(recentCommunicateTime) ? recentCommunicateTime : workOrderInfoResp.getDealTime();
                            Date date = com.drstrong.health.assistant.util.DateUtil.localDateTimeConvertToDate(lastDealTime);
                            Date rollbackTime = DateUtil.offsetSecond(date, rollbackDoingWorkorderDelaySeconds.intValue()).toJdkDate();
                            WorkOrderRollBackInfoBO workOrderRollBackInfoBO = new WorkOrderRollBackInfoBO();
                            workOrderRollBackInfoBO.setWorkOrderId(workOrderInfoResp.getId());
                            workOrderRollBackInfoBO.setRollbackTime(rollbackTime);
                            HealthExtraInfo healthExtraInfo = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
                            //不同工单区分群组id
                            String groupId = healthExtraInfo.getDoctorPatientGroupId();
                            if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), workOrderInfoResp.getBusinessType())
                                    || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), workOrderInfoResp.getBusinessType())) {
                                groupId = healthExtraInfo.getGuideConsultGroupId();
                            } else if (Objects.equals(WorkOrderBusinessType.BD_ASSISTANT.getCode(), workOrderInfoResp.getBusinessType())
                                    || Objects.equals(WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode(), workOrderInfoResp.getBusinessType())
                                    || Objects.equals(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode(),workOrderInfoResp.getBusinessType())
                            ) {
                                groupId = healthExtraInfo.getAssistantDoctorGroupId();
                            }
                            workOrderRollBackInfoBO.setGroupId(groupId);
                            redisTemplate.opsForValue().set(daWorkRollbackInfoKey, JSON.toJSONString(workOrderRollBackInfoBO), 3600 * 48, TimeUnit.SECONDS);
                            long second = DateUtil.between(new Date(),rollbackTime, DateUnit.SECOND, Boolean.FALSE);
                            RollbackDoingWorkOrderMqMsg rollbackDoingWorkOrderMqMsg = new RollbackDoingWorkOrderMqMsg();
                            rollbackDoingWorkOrderMqMsg.setDoctorAssistantErpId(da.getErpId());
                            rollbackDoingWorkOrderMqMsg.setDealTime(com.drstrong.health.assistant.util.DateUtil.localDateTimeConvertToDate(workOrderInfoResp.getDealTime()));
                            rollbackDoingWorkOrderMqMsg.setWorkOrderId(workOrderInfoResp.getId());
                        }else {
                            WorkOrderRollBackInfoBO workOrderRollBackInfoBO = JSON.parseObject(value.toString(), WorkOrderRollBackInfoBO.class);
                            Date rollBackTime = workOrderRollBackInfoBO.getRollbackTime();
                            LocalDateTime lastDealTime = recentCommunicateTime.plusSeconds(rollbackDoingWorkorderDelaySeconds);
                            Date dealRollBackTime = com.drstrong.health.assistant.util.DateUtil.localDateTimeConvertToDate(lastDealTime);
                            if (rollBackTime.before(dealRollBackTime)) {
                                rollBackTime = dealRollBackTime;
                                workOrderRollBackInfoBO.setRollbackTime(rollBackTime);
                            }
                            redisTemplate.opsForValue().set(daWorkRollbackInfoKey, JSON.toJSONString(workOrderRollBackInfoBO), 3600 * 48, TimeUnit.SECONDS);
                        }

                        // 给自动休息时间续时
                        String daAutoRestTimeKey = RedisConstant.getDaAutoRestTimeKey(da.getUcUserId());
                        String restTime = redisTemplate.opsForValue().get(daAutoRestTimeKey);
                        if (Objects.nonNull(restTime)) {
                            Date restDate = DateUtil.parse(restTime.replace("\"", "")).toJdkDate();
                            Date communicateDate = com.drstrong.health.assistant.util.DateUtil.localDateTimeConvertToDate(recentCommunicateTime);
                            Date communicateRestDate = DateUtil.offsetSecond(communicateDate, autoRestTriggerTime).toJdkDate();
                            if (restDate.before(communicateRestDate)) {
                                redisTemplate.opsForValue().set(daAutoRestTimeKey, communicateRestDate.toString());
                            }
                        }
                    });
                }catch (Exception e) {
                    log.error("处理健管回滚时间异常，doctorAssistant:{}", da);
                }
            });
        }
    }
}
