package com.drstrong.health.cure.service.reserve.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.constant.EffectiveScanConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.cure.constants.ReserveCommonConstant;
import com.drstrong.health.cure.dto.ApointRegisterStatusReqDTO;
import com.drstrong.health.cure.entity.CureReserveDetail;
import com.drstrong.health.cure.entity.DrReserveStatistics;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.*;
import com.drstrong.health.cure.plus.BsPatientFeignPlus;
import com.drstrong.health.cure.plus.DoctorFeignPlus;
import com.drstrong.health.cure.plus.OpenPlatforFeignPlus;
import com.drstrong.health.cure.plus.PatientFeignPlus;
import com.drstrong.health.cure.service.ICureReserveDetailOrderService;
import com.drstrong.health.cure.service.ICureReserveOrderService;
import com.drstrong.health.cure.service.appoint.AbApponitRegister;
import com.drstrong.health.cure.service.handler.MqMessageHandler;
import com.drstrong.health.cure.service.handler.DoctorAssistantMqHandler;
import com.drstrong.health.cure.service.reserve.IDrReserveStatisticsService;
import com.drstrong.health.cure.service.reserve.IReserveTaskService;
import com.drstrong.health.cure.service.reserve.cahce.ReserveTaskCacheManager;
import com.drstrong.health.cure.util.CureDateUtils;
import com.drstrong.health.cure.util.PropertiesHolderUtils;
import com.drstrong.health.cure.vo.doctor.AppointRegisterStatusVO;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/8/30 16:50
 */
@Service
@Slf4j
public class ReserveTaskServiceImpl implements IReserveTaskService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-M-d");

    private static final List<Integer> reserveStates = Arrays.asList(ReserveStateEnum.TO_CONSULT.getValue());

    private static final List<Integer> waitForConfirmStates = Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.MODIFY.getValue());

    @Resource
    private ICureReserveOrderService cureReserveOrderService;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private ReserveMessageProperties reserveMessageProperties;

    @Resource
    private PatientFeignPlus patientFeign;

    @Resource
    private ReserveTaskCacheManager reserveTaskCacheManager;

    @Resource
    private IDrReserveStatisticsService drReserveStatisticsService;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private BsPatientFeignPlus bsPatientFeignPlus;

    @Value("${audit.effective.scan.topic}")
    private String auditEffectiveScanTopic;

    @Value("${scan.audit.delay.seconds:5}")
    private Long scanAuditDelaySeconds;

    @Value("${followUp.reminder.begin.date:7}")
    private Long followUpReminderBeginDate;

    @Value("${official.account.push.interval.time.second:1}")
    private Integer pushIntervalTimeSecond;
    @Value("${official.account.push.number:1}")
    private Integer pushNumber;
    @Value("${rocketmq.health.cure.official.account.topic}")
    private String sendOfficialAccountTopic;

    @Resource
    private DoctorAssistantMqHandler doctorAssistantMqHandler;

    @Resource
    private ICureReserveDetailOrderService cureReserveDetailOrderService;

    @Resource
    private OpenPlatforFeignPlus openPlatforFeignPlus;

    @Resource
    private Map<String,AbApponitRegister> abApponitRegisterMap;

    /**
     * 待办失效时间
     */
    public final static int BACKLOG_EXPIRE_DAYS = 7;

    public final static String BACKLOG_TITLE = "明日复诊提醒";

    private static final String BacklogContent = "您的专属医助已和 %s 位患者确认 【明天】 (%s)的复诊安排，特此提醒您关注。";

    @Override
    @Transactional
    public void remind(Integer remindDateDiff, String reserveState, Boolean byPassCache) {
        // 0. check is triggered or not
        if (Boolean.FALSE.equals(byPassCache) && Boolean.TRUE.equals(reserveTaskCacheManager.existCache())) {
            return;
        }

        // 1. init scan time
        DateTime scanBeginDate = DateUtil.beginOfDay(DateUtil.offsetDay(DateUtil.date(), remindDateDiff));
        DateTime scanEndDate = DateUtil.endOfDay(DateUtil.offsetDay(DateUtil.date(), remindDateDiff));

        // 2. get a qualified reserve order
        List<CureReserveOrder> reserveOrders = findMatchReserveOrders(scanBeginDate, scanEndDate, reserveState);

        // 3. push template msg to patient
        sendTemplateMessage(reserveOrders);

        // 5. record the cache is guaranteed to be triggered only once a day
        reserveTaskCacheManager.setCache();
    }

    @Override
    public String statisticsTomorrow(String date) {
        String result = "";
        if (StrUtil.isEmpty(date)) {
            DateTime tomorrow = DateUtil.offsetDay(DateUtil.date(), 1);
            date = DateUtil.format(tomorrow, "yyyy-MM-dd");
        }
        log.info("statisticsTomorrow 开始处理统计医生的复诊预约时间： date={}", date);
        Date startOfDay = getStartOfDay(date);
        Date endOfDay = getEndOfDay(date);

        List<CureReserveOrder> list = cureReserveOrderService.list(Wrappers.<CureReserveOrder>lambdaQuery()
                .between(CureReserveOrder::getReserveDate, startOfDay, endOfDay)
                .eq(CureReserveOrder::getReserveType, CureReserveConstant.RESERVE_TYPE_APPOINTMENT)
                .in(CureReserveOrder::getReserveState, reserveStates));

        if (CollectionUtil.isEmpty(list)) {
            result = "未查询到需要处理的数据, 直接结束, date=" + date;
            return result;
        }

        Date now = new Date();
        int countRepeat = 0;
        List<DrReserveStatistics> drReserveStatisticsList = new ArrayList<>();
        Map<Long, List<CureReserveOrder>> map = list.stream().collect(Collectors.groupingBy(CureReserveOrder::getUcDoctorId));
        List<Long> ucDoctorIds = new ArrayList<>(map.keySet());
        // 批量查询这些doctorId对应的统计数据是否存在
        Map<Long, Boolean> statsExistenceMap = drReserveStatisticsService.batchCheckStatisticsExistForReserveDate(ucDoctorIds, startOfDay);
        for (Long ucDoctorId : map.keySet()) {
            if (statsExistenceMap.get(ucDoctorId)) {
                // 已保存直接跳过
                countRepeat++;
                continue;
            }

            List<CureReserveOrder> reserveOrders = map.get(ucDoctorId);
            Set<Long> offlineCountSet = new HashSet<>();
            Set<Long> onlineCountSet = new HashSet<>();
            Set<Long> totalCountSet = new HashSet<>();
            String content = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor.reserve.statistics.content");
            StringBuilder sb = new StringBuilder();
            for (CureReserveOrder reserveOrder : reserveOrders) {
                sb.append(reserveOrder.getId()).append(",");
                totalCountSet.add(reserveOrder.getUcPatientId());
                if (reserveOrder.getRevisitType().equals(CureReserveConstant.REVISIT_TYPE_ONLINE)) {
                    onlineCountSet.add(reserveOrder.getUcPatientId());
                }
                if (reserveOrder.getRevisitType().equals(CureReserveConstant.REVISIT_TYPE_OFFLINE)) {
                    offlineCountSet.add(reserveOrder.getUcPatientId());
                }
            }

            DrReserveStatistics drReserveStatistics = new DrReserveStatistics();
            CureReserveOrder order = reserveOrders.get(0);
            drReserveStatistics.setDoctorId(order.getDoctorId()).setUcDoctorId(order.getUcDoctorId())
                    .setTitle(DrReserveStatistics.TITLE).setReserveDate(startOfDay)
                    .setReadFlag(DrReserveStatistics.UNREAD).setStatisticsTime(now)
                    .setRevisitOfflineCount(offlineCountSet.size()).setRevisitOnlineCount(onlineCountSet.size())
                    .setRevisitTotalCount(totalCountSet.size())
                    .setContent(String.format(content, date, totalCountSet.size(), offlineCountSet.size(), onlineCountSet.size()))
                    .setRelations(sb.substring(0, sb.length() - 1));
            drReserveStatisticsList.add(drReserveStatistics);
        }

        if (CollectionUtil.isNotEmpty(drReserveStatisticsList)) {
            drReserveStatisticsService.saveBatch(drReserveStatisticsList);
            buildBacklogMqMsg(drReserveStatisticsList, date);
        }
        result = "statisticsTomorrow 结束处理统计医生的复诊预约时间 date=" + date + ", 处理数量=" + drReserveStatisticsList.size() + "，已跳过重复保存数据量=" + countRepeat;
        log.info(result);
        return result;
    }

    private void buildBacklogMqMsg(List<DrReserveStatistics> drReserveStatisticsList, String date) {
        Date datetime = DateUtil.parse(date, "yyyy-MM-dd");
        String datestr = DateUtil.format(datetime, "yyyy年MM月dd日");
        Long dateNumber = datetime.getTime();
        for (DrReserveStatistics drReserveStatistics : drReserveStatisticsList) {
            Date now = new Date();
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                    .setBacklogType(BacklogTypeEnum.DOCTOR_TOMORROW_CURE.getValue())
                    .setBacklogOperation(BacklogOperationEnum.DOCTOR_TOMORROW_CURE_GENERATE.getValue())
                    .setOwnerId(drReserveStatistics.getDoctorId())
                    .setUcOwnerId(drReserveStatistics.getUcDoctorId())
                    .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                    .setBusinessType(BacklogBusinessTypeEnum.DOCTOR_TOMORROW_CURE.getValue())
                    .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                    .setBusinessStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                    .setBacklogTitle(BACKLOG_TITLE)
                    .setBacklogContent(String.format(BacklogContent, drReserveStatistics.getRevisitTotalCount(), datestr))
                    .setBusinessId(dateNumber)
                    .setBacklogToIdentity(UserTypeEnum.DOCTOR.getValue())
                    .setBacklogToUserId(drReserveStatistics.getUcDoctorId())
                    .setRemark(drReserveStatistics.getId().toString())
                    .setExpiredTime(DateUtils.addDays(now, BACKLOG_EXPIRE_DAYS))
                    .setRemindTime(DateUtils.addDays(now, BACKLOG_EXPIRE_DAYS))
                    .setCreatedAt(now)
                    .setCreatedBy(drReserveStatistics.getUcDoctorId())
                    .setChangedAt(now)
                    .setChangedBy(drReserveStatistics.getUcDoctorId());
            doctorAssistantMqHandler.sendDoctorCureReserveBacklogCreateEvent(backlogMqMsg);
        }
    }

    @Override
    public void notConfirmReserveDeal(String startDateStr, String endDateStr) {
        Date startDate;
        Date endDate;
        if (StringUtils.isNotBlank(startDateStr) && StringUtils.isNotBlank(endDateStr)) {
            LocalDateTime startLocalDateTime = LocalDateTimeUtil.parse(startDateStr, CureDateUtils.DATE_TIME_FORMAT);
            startDate = Date.from(startLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());
            LocalDateTime endLocalDateTime = LocalDateTimeUtil.parse(endDateStr, CureDateUtils.DATE_TIME_FORMAT);
            endDate = Date.from(endLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());
        } else {
            LocalDate localDate = LocalDate.now();
            startDate = Date.from(localDate.minusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
            endDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).minusSeconds(1).toInstant());
        }
        log.info("过期预约单日期入参：startDateStr：{} endDateStr：{} startDate：{} endDate：{}", startDateStr, endDateStr, startDate, endDate);
        List<CureReserveOrder> list = cureReserveOrderService.list(Wrappers.<CureReserveOrder>lambdaQuery()
                .between(CureReserveOrder::getReserveDate, startDate, endDate)
                .eq(CureReserveOrder::getReserveType, CureReserveConstant.RESERVE_TYPE_APPOINTMENT)
                .in(CureReserveOrder::getReserveState, waitForConfirmStates));

        if (CollUtil.isEmpty(list)) {
            log.info("当前日期下没有数据需要处理：{}~{} startDate：{} endDate：{}", startDateStr, endDateStr, startDate, endDate);
            return;
        }

        // 复诊预约单处理成已失效
        for (CureReserveOrder cureReserveOrder : list) {
            cureReserveOrder.setReserveState(ReserveStateEnum.EXPIRED.getValue());
            cureReserveOrder.setUnRevisitReason(UnRevisitReasonEnum.TIME_TASK_OVER_TIME.getDesc());
            cureReserveOrderService.updateById(cureReserveOrder);
            // 重新审核
            sendEffectiveScanAuditMQ(cureReserveOrder);
        }
    }

    @Override
    public void sendOfficialAccountMessage(String dateStr, Long ucPatientId) {
        LocalDate localDate = LocalDate.now().plusDays(followUpReminderBeginDate);
        if (StrUtil.isNotBlank(dateStr)) {
            localDate = LocalDateTimeUtil.parseDate(dateStr, CureDateUtils.DATE_DAY_FORMAT);
        }
        LocalDateTime startOfDay = localDate.atStartOfDay();
        LocalDateTime endOfDay = localDate.atTime(LocalTime.MAX);
        // 查询门诊就诊、待就诊状态
        List<CureReserveOrder> list = cureReserveOrderService.list(Wrappers.<CureReserveOrder>lambdaQuery()
                .between(CureReserveOrder::getReserveDate, startOfDay, endOfDay)
                .eq(CureReserveOrder::getRevisitType, CureReserveConstant.REVISIT_TYPE_OFFLINE)
                .eq(Objects.nonNull(ucPatientId), CureReserveOrder::getUcPatientId, ucPatientId)
                .eq(CureReserveOrder::getReserveState, ReserveStateEnum.TO_CONSULT.getValue())
                .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue()));
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> ids = list.stream().map(CureReserveOrder::getId).collect(Collectors.toList());
        log.info("门诊预约挂号提醒发送公众号，预约单ids：{}", JSONObject.toJSONString(ids));
        // 按照 pushNumber 拆分数据
        int totalSize = list.size();
        int partitionCount = (int) Math.ceil((double) totalSize / pushNumber);
        for (int i = 0; i < partitionCount; i++) {
            int fromIndex = i * pushNumber;
            int toIndex = Math.min(fromIndex + pushNumber, totalSize);
            List<CureReserveOrder> partition = list.subList(fromIndex, toIndex);
            // 处理分组后的数据
            processPartition(partition, i * pushIntervalTimeSecond);
        }
    }

    @Override
    public void syncCureOrderStatus(Long reserveId) {
        //查询预约挂号+预约成功+预约时间为昨天+修改时间为升序的预约单
        CureReserveOrder cureReserveOrder = getCureReserveOrder(reserveId);
        //查询预约子表
        CureReserveDetail cureReserveDetail = getCureReserveDetail(cureReserveOrder);
        if (cureReserveDetail == null) {
            //更新预约单修改时间
            updateCureOrderTime(cureReserveOrder);
            return;
        }
        //去开放平台查询预约单的终态
        String serviceCode = cureReserveDetailOrderService.getBranchHospitalServiceCode(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getDoctorId(), null, cureReserveOrder.getHospitalId());
        //调用具体实现
        AbApponitRegister abApponitRegister = abApponitRegisterMap.get(serviceCode);
        if (Objects.isNull(abApponitRegister)) {
            return;
        }
        ApointRegisterStatusReqDTO apointRegisterStatusReqDTO = getApointRegisterStatusReqDTO(cureReserveOrder, cureReserveDetail);
        AppointRegisterStatusVO appointmentState = abApponitRegister.getAppointmentState(apointRegisterStatusReqDTO);
        //返回结果为空状态为空的都结束
        if (Objects.isNull(appointmentState) || StringUtils.isEmpty(appointmentState.getAppointmentState())) {
            //更新预约单修改时间
            updateCureOrderTime(cureReserveOrder);
            return;
        }
        //处理预约单信息
        dealCureReserve(cureReserveOrder, appointmentState);
    }

    private ApointRegisterStatusReqDTO getApointRegisterStatusReqDTO(CureReserveOrder cureReserveOrder, CureReserveDetail cureReserveDetail) {
        ApointRegisterStatusReqDTO apointRegisterStatusReqDTO = new ApointRegisterStatusReqDTO();
        apointRegisterStatusReqDTO.setRegistrationNumber(cureReserveDetail.getReserveNum());
        apointRegisterStatusReqDTO.setPatientIdCard(cureReserveOrder.getIdCard());
        apointRegisterStatusReqDTO.setUcDoctorId(cureReserveOrder.getUcDoctorId());
        apointRegisterStatusReqDTO.setDoctorId(cureReserveOrder.getDoctorId());
        apointRegisterStatusReqDTO.setShiftScheduleId(cureReserveDetail.getSchedulingId());
        return apointRegisterStatusReqDTO;
    }


    private void updateCureOrderTime(CureReserveOrder cureReserveOrder) {
        if (Objects.isNull(cureReserveOrder)) {
            return;
        }
        cureReserveOrder.setUpdateAt(new Date());
        cureReserveOrderService.updateById(cureReserveOrder);
    }

    private void dealCureReserve(CureReserveOrder cureReserveOrder, AppointRegisterStatusVO appointmentState) {
        //修改预约单状态
        Integer reserveState = getReserveState(Integer.valueOf(appointmentState.getAppointmentState()));
        if (Objects.isNull(reserveState)) {
            //更新预约单修改时间
            updateCureOrderTime(cureReserveOrder);
            return;
        }
        cureReserveOrder.setReserveState(reserveState);
        cureReserveOrder.setUpdateAt(new Date());
        cureReserveOrderService.updateById(cureReserveOrder);
        //添加日志
        cureReserveDetailOrderService.generateApponitLog(ReserveCommonConstant.ZERO_INTEGER,ReserveCommonConstant.ZERO_LONG, cureReserveOrder.getReserveSn(), AppointRegisterLogTypeEnum.TIMED_TASK_SYNCHRONIZATION.getDesc());
    }

    private CureReserveDetail getCureReserveDetail(CureReserveOrder cureReserveOrder) {
        if (Objects.isNull(cureReserveOrder)) {
            return null;
        }
        return cureReserveDetailOrderService.getCureDetailByReserveId(cureReserveOrder.getId());
    }

    private Integer getReserveState(Integer state) {
        AppointRegisterStatusEnum appointRegisterStatusEnum = AppointRegisterStatusEnum.getEnumByValue(state);
        switch (appointRegisterStatusEnum) {
            case APPOINTMENT_CANCEL:
                return ReserveStateEnum.CANCEL_APPOINTMENT.getValue();
            case OBSOLETE_ABANDONED:
                return ReserveStateEnum.APPOINTMENT_EXPIRED.getValue();
            case TAKEN_NUMBER:
                return ReserveStateEnum.TAKEN_NUMBER.getValue();
            case RETURNED_NUMBER:
                return ReserveStateEnum.RETURNED_NUMBER.getValue();
        }
        return null;
    }

    private CureReserveOrder getCureReserveOrder(Long reserveId) {
        //优先传参
        if (Objects.nonNull(reserveId)) {
            return cureReserveOrderService.getCureReserveOrderById(reserveId);
        }
        //查询昨天+预约挂号+预约成功的预约单+修改时间升序 取一条
        return cureReserveOrderService.getAppointReserveOrderByQuery();
    }

    private void processPartition(List<CureReserveOrder> partition, Integer delaySeconds) {
        // 处理拆分后的每一份数据
        log.info("门诊预约挂号提醒发送公众号-处理一份拆分数据，共 {} 条", partition.size());
        ArrayList<SendOfficialAccountMqMsg> sendOfficialAccountMqMsgs = new ArrayList<>();
        for (CureReserveOrder cureReserveOrder : partition) {
            SendOfficialAccountMqMsg sendOfficialAccountMqMsg = new SendOfficialAccountMqMsg();
            sendOfficialAccountMqMsg.setUcPatientId(cureReserveOrder.getUcPatientId());
            sendOfficialAccountMqMsg.setUcDoctorId(cureReserveOrder.getUcDoctorId());
            sendOfficialAccountMqMsg.setReserveId(cureReserveOrder.getId());
            sendOfficialAccountMqMsg.setReserveDate(DateUtil.formatDate(cureReserveOrder.getReserveDate()));
            sendOfficialAccountMqMsg.setRetryCount(0);
            sendOfficialAccountMqMsgs.add(sendOfficialAccountMqMsg);
        }
        SendOfficialAccountListMqMsg mqMsg = new SendOfficialAccountListMqMsg();
        mqMsg.setList(sendOfficialAccountMqMsgs);
        // 发送消息到队列
        mqMessageHandler.sendSelfDefineDelayMsg(sendOfficialAccountTopic, null, delaySeconds, mqMsg);
    }

    private void sendEffectiveScanAuditMQ(CureReserveOrder cureReserveOrder) {
        EffectiveScanAuditMqMsg msg = new EffectiveScanAuditMqMsg();
        BeanUtils.copyProperties(cureReserveOrder, msg);
        msg.setAuditPersonType(EffectiveScanConstant.SYSTEM_AUDIT);
        msg.setTriggerType(EffectiveScanConstant.TRIGGER_TYPE_ENSURE_RESERVE);
        msg.setCureReserveId(cureReserveOrder.getId());
        msg.setWaitForConfirmAccountType(bulidWaitForConfirmAccountType(cureReserveOrder));
        mqMessageHandler.sendSelfDefineDelayMsg(auditEffectiveScanTopic, null, scanAuditDelaySeconds, msg);
    }

    private Integer bulidWaitForConfirmAccountType(CureReserveOrder cureReserveOrder) {
        if (Objects.equals(cureReserveOrder.getDoctorConfirmType(), CureReserveConstant.CONFIRM_TYPE_TODO)) {
            return AccountTypeEnum.DOCTOR.getValue();
        }
        if (Objects.equals(cureReserveOrder.getPatientConfirmType(), CureReserveConstant.CONFIRM_TYPE_TODO)) {
            return AccountTypeEnum.PATIENT.getValue();
        }
        return -1;
    }

    /**
     * 获取给定日期当天的开始时间（Date类型，默认凌晨0点0分0秒）
     *
     * @param inputDate 输入的日期字符串
     * @return 开始时间的Date对象
     */
    public static Date getStartOfDay(String inputDate) {
        LocalDate date = LocalDate.parse(inputDate, DATE_FORMATTER);
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取给定日期当天的结束时间（Date类型，默认晚上23点59分59秒）
     *
     * @param inputDate 输入的日期字符串
     * @return 结束时间的Date对象
     */
    public static Date getEndOfDay(String inputDate) {
        LocalDate date = LocalDate.parse(inputDate, DATE_FORMATTER);
        return Date.from(date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).minusSeconds(1).toInstant());
    }

    private void sendTemplateMessage(List<CureReserveOrder> reserveOrders) {
        Map<String, List<CureReserveOrder>> patientReserveOrderMap = buildPatientReserveOrderMap(reserveOrders);

        if (CollUtil.isEmpty(patientReserveOrderMap)) {
            return;
        }

        patientReserveOrderMap.keySet().forEach(doctorAndPatientId -> {
            List<CureReserveOrder> cureReserveOrders = patientReserveOrderMap.get(doctorAndPatientId);
            if (CollUtil.isNotEmpty(cureReserveOrders)) {
                buildAndSend(doctorAndPatientId, cureReserveOrders);
            }
        });
    }

    private void buildAndSend(String doctorAndPatientId, List<CureReserveOrder> cureReserveOrders) {
        CureReserveOrder order = filterCureReserveOrderList(cureReserveOrders);
        if (null != order) {
            Map<String, Object> paramMap = Maps.newHashMap();
            if (Objects.equals(CureReserveConstant.REVISIT_TYPE_ONLINE, order.getRevisitType())) {
                paramMap.put("content", reserveMessageProperties.getReserveOnlineNoticeMsg());
            } else if (Objects.equals(CureReserveConstant.REVISIT_TYPE_OFFLINE, order.getRevisitType())) {
                paramMap.put("content", reserveMessageProperties.getReserveOfflineNoticeMsg());
            } else {
                return;
            }
            paramMap.put("patientId", getPatientId(doctorAndPatientId));
            paramMap.put("reserveId", order.getId());
            paramMap.put("doctorName", order.getDoctorName());
            paramMap.put("reserveDate", order.getReserveDate());
            paramMap.put("targetPage", String.format(reserveMessageProperties.getReserveNoticePage(), order.getId()));
            patientFeign.sendMessageNew(new TemplateMessageVO(reserveMessageProperties.getPlatformId(), reserveMessageProperties.getReserveNoticeMsgTemplateId(), JSON.toJSONString(paramMap)));
        }
    }

    private void sendDoctorNotice(DateTime scanDate, List<CureReserveOrder> reserveOrders) {
        Map<Long, List<CureReserveOrder>> doctorReserveOrderMap = buildDoctorReserveOrderMap(reserveOrders);

        if (CollUtil.isEmpty(doctorReserveOrderMap)) {
            return;
        }

        List<NoticePushMqRequest> needData = Lists.newArrayList();
        doctorReserveOrderMap.keySet().forEach(key -> {
            NoticePushMqRequest noticePushMqRequest = buildByReserveOrder(key, scanDate, doctorReserveOrderMap.get(key));
            if (null != noticePushMqRequest) {
                needData.add(noticePushMqRequest);
            }
        });

        doctorFeignPlus.batchSendDoctorNotice(needData);
    }

    private NoticePushMqRequest buildByReserveOrder(Long ucDoctorId, DateTime scanDate, List<CureReserveOrder> cureReserveOrders) {
        if (CollUtil.isNotEmpty(cureReserveOrders)) {
            NoticePushMqRequest noticePushMqRequest = new NoticePushMqRequest();
            String content = reserveMessageProperties.buildDoctorNoticeMsg(scanDate, cureReserveOrders.size());
            noticePushMqRequest.setNoticeDetailSource(NoticeTypeEnum.NOTICETYPE_SYSTEM.getSource());
            noticePushMqRequest.setNoticeTypeId(NoticeTypeEnum.NOTICETYPE_SYSTEM.getCode());
            noticePushMqRequest.setUcUserIdList(Collections.singletonList(ucDoctorId));
            noticePushMqRequest.setAccountType(AccountTypeEnum.DOCTOR.getValue());
            noticePushMqRequest.setNoticeDetailTitle(content);
            noticePushMqRequest.setNoticeDetailClientType(AccountTypeEnum.DOCTOR.getValue());
            noticePushMqRequest.setNoticeDetailSendTime(DateUtil.date());
            return noticePushMqRequest;
        }
        return null;
    }

    private Map<Long, List<CureReserveOrder>> buildDoctorReserveOrderMap(List<CureReserveOrder> reserveOrders) {
        return reserveOrders.stream().collect(Collectors.groupingBy(CureReserveOrder::getUcDoctorId));
    }

    private Map<String, List<CureReserveOrder>> buildPatientReserveOrderMap(List<CureReserveOrder> reserveOrders) {
        return reserveOrders.stream().collect(Collectors.groupingBy(x -> String.format("%s-%s", x.getDoctorId(), x.getPatientId())));
    }

    private Long getPatientId(String key) {
        List<String> result = CharSequenceUtil.split(key, StrPool.DASHED);
        return Long.parseLong(result.get(1));
    }

    private CureReserveOrder filterCureReserveOrderList(List<CureReserveOrder> reserveOrders) {
        return reserveOrders.stream().max(Comparator.comparing(CureReserveOrder::getCreatedAt)).orElse(null);
    }

    private List<CureReserveOrder> findMatchReserveOrders(DateTime scanBeginDate, DateTime scanEndDate, String reserveState) {
        List<Integer> stateList = CharSequenceUtil.split(reserveState, StrPool.COMMA).stream().map(Integer::parseInt).collect(Collectors.toList());
        return cureReserveOrderService.getByDateAndReserveStates(scanBeginDate, scanEndDate, stateList);
    }

    public static void main(String[] args) {
        DateTime beginDate = DateUtil.beginOfDay(DateUtil.offsetDay(DateUtil.date(), 2));
        DateTime endDate = DateUtil.endOfDay(DateUtil.offsetDay(DateUtil.date(), 3));
        System.out.println(beginDate);
        System.out.println(endDate);

        System.out.println(getStartOfDay("2024-4-19"));
        System.out.println(getEndOfDay("2024-4-1"));
    }
}
