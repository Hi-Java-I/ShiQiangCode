package com.drstrong.health.cure.handler;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.PatientBacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.PatientBacklogOperationEnum;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.cure.config.MqTopicConfig;
import com.drstrong.health.cure.plus.PatientFeignPlus;
import com.drstrong.health.cure.service.handler.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/8/13 9:54
 * @ClassName: PatientBacklogHandler
 * @Description : 患者待办处理器
 */
@Service
@Slf4j
public class PatientBacklogHandler {

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 【通用生成患者待办方法】处理患者待办（及时）
     */
    public void sendHandlePatientBacklogMq(Integer backlogType, Integer backlogOperation, Long ucOwnerId, Integer backlogStatus, String backlogTitle, String backlogContent, String businessId, String remark, Long operateUcId) {
        log.info("发送处理患者待办MQ, backlogType:{}, backlogOperation:{}, businessId:{}", backlogType, backlogOperation, businessId);
        PatientBacklogMqMsg msg = PatientBacklogMqMsg.builder()
                .backlogType(backlogType)
                .backlogOperation(backlogOperation)
                .ucOwnerId(ucOwnerId)
                .backlogStatus(backlogStatus)
                .backlogTitle(backlogTitle)
                .backlogContent(backlogContent)
                .businessId(businessId)
                .remark(remark)
                .operateUcId(operateUcId)
                .build();
        // 发送处理患者待办MQ
        mqMessageHandler.sendMsg(mqTopicConfig.getCureHandlePatientBacklogTopic(), null, msg);
    }

    /**
     * 【通用生成患者待办方法】处理患者待办（延迟）
     */
    public void sendHandlePatientBacklogDelayMq(Integer backlogType, Integer backlogOperation, Long ucOwnerId, Integer backlogStatus, String backlogTitle, String backlogContent, String businessId, String remark, Long operateUcId, long delaySeconds) {
        log.info("发送处理患者待办延迟MQ, backlogType:{}, backlogOperation:{}, businessId:{}", backlogType, backlogOperation, businessId);
        PatientBacklogMqMsg msg = PatientBacklogMqMsg.builder()
                .backlogType(backlogType)
                .backlogOperation(backlogOperation)
                .ucOwnerId(ucOwnerId)
                .backlogStatus(backlogStatus)
                .backlogTitle(backlogTitle)
                .backlogContent(backlogContent)
                .businessId(businessId)
                .remark(remark)
                .operateUcId(operateUcId)
                .build();
        // 发送处理患者待办延迟MQ
        mqMessageHandler.sendSelfDefineDelayMsg(mqTopicConfig.getCureHandlePatientBacklogTopic(), null, delaySeconds, msg);
    }

    /**
     * 【通用完成/失效患者待办方法】发送患者待办（完成 or 失效）
     */
    public void sendCompleteOrInvalidPatientBacklogMq(Integer patientBacklogType, Integer operationValue, String businessId) {
        this.sendHandlePatientBacklogMq(patientBacklogType, operationValue, null, null, null, null,
                businessId, null, null);
    }

    /**
     * 【通用完成/失效患者待办方法】发送患者待办延迟MQ（完成 or 失效）
     */
    public void sendCompleteOrInvalidPatientBacklogDelayMq(Integer patientBacklogType, Integer operationValue, String businessId, long delaySeconds) {
        this.sendHandlePatientBacklogDelayMq(patientBacklogType, operationValue, null, null, null, null,
                businessId, null, null, delaySeconds);
    }

    /**
     * 生成【复诊预约】患者待办
     */
    public void sendCreateCureReserveBacklogMq(Long ucPatientId, Long ucDoctorId, String cureReserveId, String reserveTime) {
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue(), PatientBacklogOperationEnum.CREATE_CURE_RESERVE.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.CURE_RESERVE.getDesc(), null,
                cureReserveId, reserveTime, ucDoctorId);
    }

    /**
     * 生成【复诊提醒】患者待办
     */
    public void sendCreateCureRemindBacklogMq(Long ucPatientId, Long ucDoctorId, String cureReserveId, String reserveTime) {
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue(), PatientBacklogOperationEnum.CREATE_CURE_REMIND.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.CURE_REMIND.getDesc(), null,
                cureReserveId, reserveTime, ucDoctorId);
    }

    /**
     * 定时任务——失效【复诊预约】患者待办（查询一年的数据，看对应的复诊预约时间，是否已经失效）
     * 失效条件：超过预约单复诊日期时间
     * 执行时间：凌晨1:30
     */
    public void invalidCureReservePatientBacklog(String param, List<Long> ucPatientIdList) {
        log.info("定时任务——失效【复诊预约】患者待办，param:{}", param);
        // 查询到所有【复诊预约】患者待办
        LocalDateTime now = StrUtil.isBlank(param) ? LocalDateTime.now() : LocalDateTime.parse(param, FORMATTER);
        LocalDateTime startTime = now.minusYears(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endTime = startTime.plusYears(1).minusNanos(1);
        QueryPatientBacklogReq req = QueryPatientBacklogReq.builder()
                .backlogBusinessType(PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue())
                .searchStartTime(startTime)
                .searchEndTime(endTime)
                .build();
        if (CollectionUtil.isNotEmpty(ucPatientIdList)) {
            req.setPatientUcIdList(ucPatientIdList);
        }
        List<PatientBacklogVO> patientBacklogVOList = patientFeignPlus.queryPatientBacklogList(req);
        if (CollectionUtil.isEmpty(patientBacklogVOList)) {
            return;
        }
        // 看对应的复诊预约时间，看当前时间是否已经超过，如果超过了，需要失效
        for (PatientBacklogVO patientBacklogVO : patientBacklogVOList) {
            String reserveTimeStr = patientBacklogVO.getRemark();
            if (StrUtil.isBlank(reserveTimeStr)) {
                log.warn("待办ID:{} 的remark字段为空，跳过处理", patientBacklogVO.getId());
                continue;
            }
            // 解析预约时间字符串
            LocalDateTime reserveTime = LocalDateTime.parse(reserveTimeStr, FORMATTER);

            // 判断当前时间是否超过预约时间
            if (now.isAfter(reserveTime)) {
                // 失效对应的【复诊预约】患者待办
                this.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue(),
                        PatientBacklogOperationEnum.EXPIRE_CURE_RESERVE.getValue(), patientBacklogVO.getBusinessId());
            }
        }
    }

    /**
     * 定时任务——失效【复诊提醒】患者待办
     * 失效条件：超过待就诊复诊日期24点
     * 执行时间：凌晨0:00
     */
    public void invalidCureRemindPatientBacklog(String param, List<Long> ucPatientIdList) {
        log.info("定时任务——失效【复诊提醒】患者待办，param:{}", param);
        // 查询到当天的所有【复诊提醒】患者待办
        LocalDateTime now = StrUtil.isBlank(param) ? LocalDateTime.now() : LocalDateTime.parse(param, FORMATTER);
        LocalDateTime startTime = now.minusYears(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endTime = startTime.plusYears(1).minusNanos(1);
        QueryPatientBacklogReq req = QueryPatientBacklogReq.builder()
                .backlogBusinessType(PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue())
                .searchStartTime(startTime)
                .searchEndTime(endTime)
                .build();
        if (CollectionUtil.isNotEmpty(ucPatientIdList)) {
            req.setPatientUcIdList(ucPatientIdList);
        }
        List<PatientBacklogVO> patientBacklogVOList = patientFeignPlus.queryPatientBacklogList(req);
        if (CollectionUtil.isEmpty(patientBacklogVOList)) {
            return;
        }
        // 看当前时间，是否已经超过就诊复诊日期的24点
        for (PatientBacklogVO patientBacklogVO : patientBacklogVOList) {
            String reserveTimeStr = patientBacklogVO.getRemark();
            if (StrUtil.isBlank(reserveTimeStr)) {
                log.warn("待办ID:{} 的remark字段为空，跳过处理", patientBacklogVO.getId());
                continue;
            }
            // 解析预约时间字符串
            LocalDateTime reserveTime = LocalDateTime.parse(reserveTimeStr, FORMATTER);
            LocalDate reserveDate = reserveTime.toLocalDate();

            // 计算失效时间点（复诊日期的下一天00:00:00）
            LocalDateTime invalidTime = reserveDate.plusDays(1).atStartOfDay();

            // 判断当前时间是否超过失效时间点
            if (now.isAfter(invalidTime) || now.isEqual(invalidTime)) {
                // 失效对应的【复诊提醒】患者待办
                this.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue(),
                        PatientBacklogOperationEnum.EXPIRE_CURE_REMIND.getValue(), patientBacklogVO.getBusinessId()
                );
            }
        }
    }

    /**
     * 生成【视频咨询】患者待办
     */
    public void sendCreateVideoConsultBacklogMq(Long ucPatientId, Long ucDoctorId, String consultId) {
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.VIDEO_CONSULT.getValue(), PatientBacklogOperationEnum.CREATE_VIDEO_CONSULT.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.VIDEO_CONSULT.getDesc(), null,
                consultId, null, ucDoctorId);
    }
}
