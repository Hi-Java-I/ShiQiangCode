package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.strong.letao.work.order.model.request.health.BindCallbackRequest;
import cn.strong.letao.work.order.model.request.transfer.StatusChangeEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.cache.PopUpCacheManager;
import com.drstrong.health.assistant.config.MqConfig;
import com.drstrong.health.assistant.constants.RedisConstant;
import com.drstrong.health.assistant.constants.ShiftStatusSwitchReasonConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.entity.DaDoctorAssistant;
import com.drstrong.health.assistant.entity.DaShiftStatusLog;
import com.drstrong.health.assistant.enums.DoctorAssistantRestOperationTypeEnum;
import com.drstrong.health.assistant.enums.ShiftStatusEnum;
import com.drstrong.health.assistant.enums.StatusEnum;
import com.drstrong.health.assistant.enums.SwitchShiftTypeEnum;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.DaDoctorAssistantFeignPlus;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.dto.DaShiftStatusLogDTO;
import com.drstrong.health.assistant.model.response.AutoChangeStatusVO;
import com.drstrong.health.assistant.model.response.DoctorAssistantShiftStatusDetailVO;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.service.*;
import com.drstrong.health.assistant.util.DateUtil;
import com.drstrong.health.common.constant.DaWarningTipConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.DoctorAssistantRestMsg;
import com.drstrong.health.common.mq.workOrder.base.RestRollbackWorkOrderMqMsg;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.common.uaa.mq.UaaMqConstants;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.remote.api.tccc.TcccRecordApi;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.enums.FlagEnum;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * <p>
 * 医生助手信息表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-28
 */
@Service
@Slf4j
public class DaDoctorAssistantServiceImpl implements IDaDoctorAssistantService {

    @Autowired
    private IDaShiftStatusLogService daShiftStatusLogService;

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Autowired
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private IDaWarningTipService daWarningTipService;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;

    @Resource
    private IDaDoctorPatientRelationService daDoctorPatientRelationService;

    @Value(value = "${doctor.assistant.type.value:1}")
    private Integer doctorAssistantType;

    @Value("${doctor.assistant.continue.untreated.times:3}")
    private Long doctorAssistantContinueUntreatedTimes;

    @Value("${rocketmq.doctor.assistant.rest.rollback.workorder.topic}")
    private String restRollbackWorkorderTopic;

    @Value("${rocketmq.doctor.assistant.auto.rest.topic}")
    private String doctorAssistantAutoRestTopic;

    @Value("${doctor.assistant.auto.rest.startTime:0}")
    private Integer autoRestStartTime;

    @Value("${doctor.assistant.auto.rest.endTime:28800}")
    private Integer autoRestEndTime;

    @Value("${doctor.assistant.auto.rest.triggerTime:3600}")
    private Integer autoRestTriggerTime;

    @Autowired
    private ImServiceApi imServiceApi;

    @Resource
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private TcccRecordApi tcccRecordApi;

    @Autowired
    private IWorkOrderService workOrderService;

    @Autowired
    private PopUpCacheManager popUpCacheManager;

    @Resource
    MqConfig mqConfig;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void switchShiftStatus(Long ucUserId, Integer shiftStatus, String switchReason, Integer switchShiftType) {
        DaDoctorAssistantVO vo = daDoctorAssistantFacade.selectByUcUserId(ucUserId).getData();
        if (shiftStatus.equals(vo.getShiftStatus())) {
            log.info("[医生助手]原坐班状态和新坐班状态相同，不做操作，坐班状态：{}", ShiftStatusEnum.getDescriptionByValue(shiftStatus));
            return;
        }
        doSwitchShiftStatus(shiftStatus, vo, RollBackDetailTypeEnum.DEAL_TO_REST.getCode(), switchReason, switchShiftType);
    }

    @Override
    public void doSwitchShiftStatus(Integer shiftStatus, DaDoctorAssistantVO vo, Integer rollbackType, String switchReason, Integer switchShiftType) {
        //        workOrderService.workOrderToWaitAllot(ucUserId, shiftStatus);
        Long ucUserId = vo.getUcUserId();
        // 异步记录日志
        daShiftStatusLogService.asyncSave(BeanUtil.toBean(DaShiftStatusLogDTO.buildDefault(ucUserId, vo.getShiftStatus(), shiftStatus, vo.getDepartmentIds(), switchReason, switchShiftType), DaShiftStatusLog.class));
        daDoctorAssistantFacade.updateShiftStatus(ucUserId, shiftStatus);
        //状态切换通知中台
//        changeShiftStatusNotice(ucUserId, shiftStatus);
        //维护医生助手坐班状态sorted set
//        updateRedisSortedSet(ucUserId, shiftStatus);
        maintainDoctorAssistantUntreated(vo, shiftStatus, rollbackType);
    }

    private void maintainDoctorAssistantUntreated(DaDoctorAssistantVO vo, Integer shiftStatus, Integer rollbackType) {
        log.info("id为：{}的健管切换坐班状态为：{}", vo.getUcUserId(), ShiftStatusEnum.getDescriptionByValue(shiftStatus));
        if (Objects.equals(ShiftStatusEnum.REST.getValue(), shiftStatus)) {
            this.doctorAssistantUntreatedNote(vo.getErpId(), WorkOrderConstant.OPERATE_TYPE_REST);
            // 工单回滚
            RestRollbackWorkOrderMqMsg msg = new RestRollbackWorkOrderMqMsg();
            msg.setRollBackDetailType(rollbackType);
            msg.setDoctorAssistantErpId(vo.getErpId());
            mqMessageHandler.sendMsg(restRollbackWorkorderTopic, null, msg);
        }
        // 切换坐班拒收状态，需要计算自动休息时间
        if (Objects.equals(ShiftStatusEnum.ON_DUTY_REJECT.getValue(), shiftStatus)) {
            workOrderService.trimAllotWorkOrderListByErpId(vo.getErpId());
            LocalDateTime now = LocalDateTime.now();
            int second = now.getHour() * 3600 + now.getMinute() * 60 + now.getSecond();
            if (second >= autoRestStartTime && second <= autoRestEndTime) {
                String daAutoRestTimeKey = RedisConstant.getDaAutoRestTimeKey(UserUtil.getUserId());
                redisTemplate.opsForValue().set(daAutoRestTimeKey, cn.hutool.core.date.DateUtil.offsetSecond(new Date(), autoRestTriggerTime).toJdkDate().toString());
                //需要再发送一个延时消息，确保浏览器关闭后也能触发自动休息
                DoctorAssistantRestMsg doctorAssistantRestMsg = new DoctorAssistantRestMsg();
                doctorAssistantRestMsg.setUserId(vo.getUcUserId());
                doctorAssistantRestMsg.setType(DoctorAssistantRestOperationTypeEnum.REST.getType());
                mqMessageHandler.sendSelfDefineDelayMsg(doctorAssistantAutoRestTopic, null, autoRestTriggerTime, doctorAssistantRestMsg);
            }
        }

    }

    /**
     * @title 医生助手坐班状态sorted set
     * @description 分配工单时使用
     * @author liping
     * @create 2023/11/1
     * @version 1.0
     * @param[1] ucUserId
     * @param[2] shiftStatus
     * 暂时注释，原因：redisTemplate.opsForZSet()时，此方法RedissionConnection中没有实现，
     * 最终调用到了父类DefaultedRedisConnection中，而父类实现已废弃, 返回this,
     * 造成递归调用自己，导致栈溢出
     */
//    private void updateRedisSortedSet(Long ucUserId, Integer shiftStatus) {
//        log.info("id为：{}的健管切换坐班状态为：{}", ucUserId, ShiftStatusEnum.getDescriptionByValue(shiftStatus));
//        if (Objects.equals(ShiftStatusEnum.ON_DUTY.getValue(), shiftStatus)) {
//            log.info("sortedSet增加当前健管信息");
//            redisTemplate.opsForZSet().add(RedisKeyGenerator.DOCTOR_ASSISTANT_ON_DUTY_ZSET, ucUserId, DateUtil.getCurrentTimeMillis());
//        } else {
//            log.info("sortedSet删除当前健管信息");
//            redisTemplate.opsForZSet().remove(RedisKeyGenerator.DOCTOR_ASSISTANT_ON_DUTY_ZSET, ucUserId);
//        }
//    }

    @Override
    public List<DaDoctorAssistant> queryAllUser(Long ucUserId) {
        Result<DaDoctorAssistantVO> resultDaDoctorAssistant = daDoctorAssistantFacade.selectByUcUserIdAndNotDel(ucUserId);
        if (resultDaDoctorAssistant == null || resultDaDoctorAssistant.getData() == null) {
            throw new BusinessException("医助工单池类型不存在:" + ucUserId);
        }
        Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectAllUserByWorkOrderType(ucUserId, resultDaDoctorAssistant.getData().getWorkOrderType());
        if (result == null || CollectionUtils.isEmpty(result.getData())) {
            throw new BusinessException("医助不存在");
        }
        return result.getData().stream().map(l -> {
            DaDoctorAssistant daDoctorAssistant = new DaDoctorAssistant();
            BeanUtils.copyProperties(l, daDoctorAssistant);
            return daDoctorAssistant;
        }).collect(Collectors.toList());
    }

    @Override
    public DaDoctorAssistantVO queryDoctorAssistantByUserId(Long assistantBdUcUserId) {
        Result<DaDoctorAssistantVO> resultDaDoctorAssistant = daDoctorAssistantFacade.selectByUcUserIdAndNotDel(assistantBdUcUserId);
        return resultDaDoctorAssistant.getData();
    }

    @Override
    public List<DaDoctorAssistant> queryTransferUserList(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        List<DaDoctorAssistantVO> voList = daDoctorAssistantFeignPlus.selectByShiftStatusAndType(ShiftStatusEnum.ON_DUTY.getValue(), doctorAssistantType);
        if (CollUtil.isEmpty(voList)) {
            return new ArrayList<>();
        }
        voList.removeIf(vo -> Objects.equals(ucUserId, vo.getUcUserId()));
        List<DaDoctorAssistant> returnList = BeanUtil.copyToList(voList, DaDoctorAssistant.class);
        List<Long> relationUcUserIdList = daDoctorPatientRelationService.getRelationUcUserIdListByUcUserId(ucUserId);
        for (DaDoctorAssistant daDoctorAssistant : returnList) {
            if (relationUcUserIdList.stream().anyMatch(id -> Objects.equals(id, daDoctorAssistant.getUcUserId()))) {
                daDoctorAssistant.setRelationWorkOrderHaveFlag(YesNoEnum.YES.getValue());
            } else {
                daDoctorAssistant.setRelationWorkOrderHaveFlag(YesNoEnum.NO.getValue());
            }
        }
        returnList = returnList.stream().sorted(Comparator.comparing(DaDoctorAssistant::getRelationWorkOrderHaveFlag).reversed().thenComparing(DaDoctorAssistant::getChangedAt)).collect(Collectors.toList());
        return returnList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doctorAssistantUntreatedNote(String erpId, Integer operateType) {
        DaDoctorAssistantVO vo = daDoctorAssistantFeignPlus.selectByErpId(erpId);
        String redisKey = RedisKeyGenerator.genDoctorAssistantUntreatedTimesKey(erpId);
        long expireSeconds = DateUtil.getSecondsUntilMidnight();
        if (expireSeconds <= 0) {
            expireSeconds = 1;
        }
        Long count = getUntreatedTimesByKey(redisKey);
        switch (operateType) {
            case WorkOrderConstant.OPERATE_TYPE_ROLLBACK_PENDING_NO_DEAL:
                count = redisTemplate.opsForValue().increment(redisKey);
                redisTemplate.expire(redisKey, expireSeconds, TimeUnit.SECONDS);
                //发送消息通知前端拒收数
                Map<String,Object> content = new HashMap<>();
                content.put("ucAssistantId", vo.getUcUserId());
                content.put("currentContinueUntreatedTimes", count);
                content.put("doctorAssistantContinueUntreatedTimes", doctorAssistantContinueUntreatedTimes);
                imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), vo.getUcUserId(), String.valueOf(MsgTypeEnum.ASSISTANT_ROLL_BACK_PENDING_WORK_ORDER.getBusinessType()), content);
                log.info("erpId为：{}工单待分配回滚，摸鱼次数+1，当前摸鱼次数为：{}", erpId, count);
                break;
            case WorkOrderConstant.OPERATE_TYPE_ROLLBACK_DOING_NO_DEAL:
                log.info("erpId为：{}工单处理中回滚，不做处理", erpId);
                break;
            case WorkOrderConstant.OPERATE_TYPE_DEAL:
                log.info("erpId为：{}工单处理，摸鱼次数清0", erpId);
                redisTemplate.opsForValue().set(redisKey, 0, expireSeconds, TimeUnit.SECONDS);
                break;
            case WorkOrderConstant.OPERATE_TYPE_TRANSFER:
                log.info("erpId为：{}工单转交，摸鱼次数清0", erpId);
                redisTemplate.opsForValue().set(redisKey, 0, expireSeconds, TimeUnit.SECONDS);
                break;
            case WorkOrderConstant.OPERATE_TYPE_COMPLETE:
                log.info("erpId为：{}工单完成，摸鱼次数清0", erpId);
                redisTemplate.opsForValue().set(redisKey, 0, expireSeconds, TimeUnit.SECONDS);
                break;
            case WorkOrderConstant.OPERATE_TYPE_REST:
                log.info("erpId为：{}切换坐班状态为休息中，摸鱼次数清0", erpId);
                redisTemplate.opsForValue().set(redisKey, 0, expireSeconds, TimeUnit.SECONDS);
                break;
            default:
                log.info("根据constant值：{}未找到对应操作", operateType);
                return;
        }

        if (count != null && count >= doctorAssistantContinueUntreatedTimes) {
            // 插入预警数据
            daWarningTipService.insertWarningTipRecord(vo.getRealName(), 0L, DaWarningTipConstant.WARNING_TYPE_NOT_HANDLE);
            // 发送MQ让医助转成拒收状态处理 通过透传消息通知前端切换坐班状态，因为需要区分坐班休息原因
            //UserMessage message = UserMessage.builder().ucUserId(vo.getUcUserId()).roleId(AccountTypeEnum.DOCTOR_ASSISTANT.getValue()).build();
            //mqMessageHandler.sendMsg(mqConfig.getWorkOrderUaaNotificationTopic(), mqConfig.getWorkOrderUaaLogoutTag(), message);
            // 发送消息通知前端下线
//            sendImMessageNoticeForceRest(vo.getUcUserId());
            redisTemplate.opsForValue().set(redisKey, 0, expireSeconds, TimeUnit.SECONDS);
        }
    }

    private void sendImMessageNoticeForceRest(Long ucUserId) {
        Map<String,Object> content = new HashMap<>();
        content.put("ucAssistantId", ucUserId);
        imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), ucUserId, String.valueOf(MsgTypeEnum.ASSISTANT_FORCE_REST.getBusinessType()), content);
    }

    @Override
    public List<DaDoctorAssistant> queryDoctorAssistantListByAllocateTag(Integer allocateTag) {
        List<String> erpIdList = workOrderCenterFeignPlus.queryErpSnsByAllocateTag(allocateTag);
        if (CollUtil.isNotEmpty(erpIdList)) {
            Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectByErpIdList(erpIdList);
            return BeanUtil.copyToList(result.getData(), DaDoctorAssistant.class);
        }
        return new ArrayList<>();
    }

    @Override
    public Boolean queryIsPopUp(Integer sceneType) {
        if (popUpCacheManager.hasKey(sceneType, UserUtil.getUserId())) {
            return false;
        }
        popUpCacheManager.setIfAbsent(sceneType, UserUtil.getUserId());
        return true;
    }

    @Override
    public DoctorAssistantShiftStatusDetailVO queryShiftDetail() {
        DoctorAssistantShiftStatusDetailVO doctorAssistantShiftStatusDetailVO = new DoctorAssistantShiftStatusDetailVO();
        DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFacade.selectByUcUserId(UserUtil.getUserId()).getData();
        doctorAssistantShiftStatusDetailVO.setShiftStatus(daDoctorAssistantVO.getShiftStatus());
        doctorAssistantShiftStatusDetailVO.setDoctorAssistantContinueUntreatedTimes(doctorAssistantContinueUntreatedTimes);
        doctorAssistantShiftStatusDetailVO.setAutoRestStartTime(autoRestStartTime);
        doctorAssistantShiftStatusDetailVO.setAutoRestEndTime(autoRestEndTime);
        doctorAssistantShiftStatusDetailVO.setAutoRestTriggerTime(autoRestTriggerTime);
        LocalDateTime localDateTime = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime startTime = localDateTime.plusSeconds(autoRestStartTime);
        LocalDateTime endTime = localDateTime.plusSeconds(autoRestEndTime);
        //处于坐班接收状态计算拒收数，坐班拒收状态计算自动休息时间，休息什么都不计算
        if (ShiftStatusEnum.ON_DUTY.getValue().equals(daDoctorAssistantVO.getShiftStatus())) {
            String redisKey = RedisKeyGenerator.genDoctorAssistantUntreatedTimesKey(daDoctorAssistantVO.getErpId());
            doctorAssistantShiftStatusDetailVO.setCurrentContinueUntreatedTimes(getUntreatedTimesByKey(redisKey));
        }else if (ShiftStatusEnum.ON_DUTY_REJECT.getValue().equals(daDoctorAssistantVO.getShiftStatus())
                && (startTime.isBefore(LocalDateTime.now()) && endTime.isAfter(LocalDateTime.now()))){
            //查询自动休息时间
            String daAutoRestTimeKey = RedisConstant.getDaAutoRestTimeKey(UserUtil.getUserId());
            Object restTimeValue = redisTemplate.opsForValue().get(daAutoRestTimeKey);
            if (Objects.nonNull(restTimeValue)) {
                Date restTime = cn.hutool.core.date.DateUtil.parse(restTimeValue.toString().replace("\"", ""));
                long second = cn.hutool.core.date.DateUtil.between(new Date(), restTime, DateUnit.SECOND, Boolean.FALSE);
                doctorAssistantShiftStatusDetailVO.setCurrentAutoRestTime(Integer.parseInt(Math.max(second,1) + ""));
            }
        }
        return doctorAssistantShiftStatusDetailVO;
    }

    @Override
    public AutoChangeStatusVO autoUpdateShiftStatus(Integer shiftStatus, String switchReason) {
        Date now = new Date();
        AutoChangeStatusVO autoChangeStatusVO = new AutoChangeStatusVO().setChangeFlag(Boolean.FALSE);
        DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFacade.selectByUcUserId(UserUtil.getUserId()).getData();
        if (shiftStatus.equals(daDoctorAssistantVO.getShiftStatus())) {
            log.info("[医生助手]坐班状态和新坐班状态相同，不做操作，坐班状态：{}", ShiftStatusEnum.getDescriptionByValue(shiftStatus));
            return autoChangeStatusVO;
        }
        Long untreatedTimes = getUntreatedTimesByKey(daDoctorAssistantVO.getErpId());
        String daAutoRestTimeKey = RedisConstant.getDaAutoRestTimeKey(UserUtil.getUserId());
        Object restTimeValue = redisTemplate.opsForValue().get(daAutoRestTimeKey);
        Date restTime = Optional.ofNullable(restTimeValue).map(item -> cn.hutool.core.date.DateUtil.parse(item.toString().replace("\"", "")).toJdkDate()).orElse(new Date(0L));
        if (ShiftStatusEnum.ON_DUTY_REJECT.getValue().equals(shiftStatus)) {
            if (untreatedTimes >= doctorAssistantContinueUntreatedTimes) {
                daDoctorAssistantFacade.updateShiftStatus(UserUtil.getUserId(), shiftStatus);
                daShiftStatusLogService.asyncSave(BeanUtil.toBean(DaShiftStatusLogDTO.buildDefault(UserUtil.getUserId(), daDoctorAssistantVO.getShiftStatus(), shiftStatus, daDoctorAssistantVO.getDepartmentIds(), switchReason, SwitchShiftTypeEnum.AUTO_SWITCH_WORK_SHIFT.getValue()), DaShiftStatusLog.class));
                autoChangeStatusVO.setChangeFlag(Boolean.TRUE);
                //修改自动休息的时间
                redisTemplate.opsForValue().set(daAutoRestTimeKey, cn.hutool.core.date.DateUtil.offsetSecond(now, autoRestTriggerTime).toJdkDate());
            }else {
                autoChangeStatusVO.setCurrentRejectNum(untreatedTimes);
            }
        }else if (ShiftStatusEnum.REST.getValue().equals(shiftStatus)) {
            // 多次分配未处理直接切换为休息中
            if (ShiftStatusSwitchReasonConstant.REJECT_TICKET_LIMIT_REACHED.equals(switchReason)) {
                this.doSwitchShiftStatus(ShiftStatusEnum.REST.getValue(), daDoctorAssistantVO, RollBackDetailTypeEnum.PENDING_OVER_FOUR_TIME.getCode(),  switchReason, SwitchShiftTypeEnum.AUTO_SWITCH_WORK_SHIFT.getValue());
                autoChangeStatusVO.setChangeFlag(Boolean.TRUE);
                return autoChangeStatusVO;
            }
            Date finalWorkTime = null;
            if (restTime.compareTo(now) <= 0) {
                CommonResponse<ChatRecordDTO> lastMsgRecord = imChatRecordApi.getLastMsgRecord(daDoctorAssistantVO.getUcUserId(), AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
                Date date = new Date(lastMsgRecord.getData().getTimestamp());
                TcccTimeRequest request = TcccTimeRequest.builder().ucUserFirst(daDoctorAssistantVO.getUcUserId()).timeFrom(LocalDateTime.now().plusSeconds(autoRestTriggerTime * -1L)).timeTo(LocalDateTime.now()).build();
                List<CdrVO> cdrVOS = tcccRecordApi.findListByUcCallerIdAndUcCalleeIdOneWay(request);
                Date cdrEndTime = Optional.ofNullable(cdrVOS).orElse(Collections.emptyList()).stream().max(Comparator.comparing(CdrVO::getEndTime)).map(CdrVO::getEndTime).orElse(null);
                finalWorkTime = Optional.ofNullable(date).orElse(new Date(0L)).before(Optional.ofNullable(cdrEndTime).orElse(new Date(0L))) ? cdrEndTime : date;
                if (Objects.isNull(finalWorkTime) || cn.hutool.core.date.DateUtil.offsetSecond(finalWorkTime, autoRestTriggerTime).toJdkDate().compareTo(now) <= 0) {
                    daDoctorAssistantFacade.updateShiftStatus(UserUtil.getUserId(), shiftStatus);
                    autoChangeStatusVO.setChangeFlag(Boolean.TRUE);
                    daShiftStatusLogService.asyncSave(BeanUtil.toBean(DaShiftStatusLogDTO.buildDefault(UserUtil.getUserId(), daDoctorAssistantVO.getShiftStatus(), shiftStatus, daDoctorAssistantVO.getDepartmentIds(), switchReason, SwitchShiftTypeEnum.AUTO_SWITCH_WORK_SHIFT.getValue()), DaShiftStatusLog.class));
                }else {
                    Date finalRestTime = cn.hutool.core.date.DateUtil.offsetSecond(finalWorkTime, autoRestTriggerTime).toJdkDate();
                    autoChangeStatusVO.setChangeTime((int) cn.hutool.core.date.DateUtil.between(now, finalRestTime, DateUnit.SECOND, Boolean.FALSE));
                    redisTemplate.opsForValue().set(daAutoRestTimeKey, cn.hutool.core.date.DateUtil.offsetSecond(finalWorkTime, autoRestTriggerTime).toJdkDate().toString());
                }
            }else {
                autoChangeStatusVO.setChangeTime((int)cn.hutool.core.date.DateUtil.between(now, restTime, DateUnit.SECOND, Boolean.FALSE));
            }
        }
        return autoChangeStatusVO;
    }


    /**
     * @title 初始化健管缓存中未处理工单次数数据
     * @description
     * @author liping
     * @create 2023/11/29
     * @version 1.0
     * @param[1] redisKey
     * @return Long
     */
    private Long getUntreatedTimesByKey(String redisKey) {
        Object times = redisTemplate.opsForValue().get(redisKey);
        if (times == null) {
            return 0L;
        }
        return Long.valueOf(times.toString());
    }

    private void changeShiftStatusNotice(Long userId, Integer shiftStatus) {
        Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(userId);
        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantVOResult.getData();
        StatusChangeEventReq statusChangeEventReq = new StatusChangeEventReq();
        statusChangeEventReq.setBelongUserErpSn(daDoctorAssistant.getErpId());
        statusChangeEventReq.setBelongUserId(userId);
        statusChangeEventReq.setChangeType(Arrays.asList(ShiftStatusEnum.ON_DUTY.getValue(),ShiftStatusEnum.ON_DUTY_REJECT.getValue()).contains(shiftStatus) ? DockingConstant.SHIFT_STATUS_REST_TO_WORKING : DockingConstant.SHIFT_STATUS_WOKING_TO_REST);
        statusChangeEventReq.setEventName(WorkOrderCenterEventTypeEnum.DA_CHANGE_SHIFTSTATUS.getValue());
        statusChangeEventReq.setTenantId(DockingConstant.TENANT_ID);
        statusChangeEventReq.setRequestId(IdWorker.getId());
        JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(statusChangeEventReq));
        log.info("坐班状态切换通知 :{}", jsonObject);
    }
}
