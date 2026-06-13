package com.naiterui.ehp.bs.doctor.utils;

import java.util.Date;

import org.springframework.util.Assert;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.constants.PatientIntelligentLabel;
import com.naiterui.ehp.bp.utils.date.DateUtil;

import lombok.extern.slf4j.Slf4j;

/**
 * <pre>
 *      患者智能标签
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/8/1 下午1:35
 * @since 1.0.0
 */
@Slf4j
public class PatientIntelligentLabelUtil {
    /**
     * 设置X天无药
     *
     * @param doctorId  医生ID
     * @param patientId 患者id
     * @param date      复诊时间
     */
    public static void putXDayNoMedicine(Long doctorId, Long patientId, Date date) {
        String revisitTimeKey = PatientIntelligentLabel.getXDayNoMedicineKey(doctorId);
        Assert.notNull(patientId, "设置复诊时间失败，患者ID不能为null");
        Assert.notNull(date, String.format("设置复诊时间失败，X天无药时间不能为null，医生id:%s 患者id:%s", doctorId, patientId));
        RedisUtil.hashOps().hsetObject(revisitTimeKey, patientId + "", date);
    }

    /**
     * 有效复诊会话标识（会话中存在已支付订单,包括退款）
     *
     * @param patientId
     * @param sessionId
     */
    public static void putRevisitFlag(Long doctorId, Long patientId, Long sessionId) {
        log.info("有效复诊会话标识,doctorId={},patientId={},sessionId={}",doctorId,patientId,sessionId);
        String revisitFlagKey = PatientIntelligentLabel.getRevisitFlagKey(doctorId);
        String revisitCheckKey = PatientIntelligentLabel.getRevisitCheckKey();
        Assert.notNull(patientId, "设置有效复诊会话标识，患者ID不能为null");
        Assert.notNull(sessionId, String.format("设置有效复诊会话标识，会话标识间不能为null，患者id:%s", patientId));
        if (RedisUtil.hashOps().hexist(revisitCheckKey, sessionId + "")) {
            return;
        }
        RedisUtil.hashOps().hset(revisitCheckKey, sessionId + "", sessionId + "");
        RedisUtil.hashOps().hincrby(revisitFlagKey, patientId + "", 1L);
    }

    /**
     * 会话统计信息标识
     *
     * @param doctorId
     * @param patientId
     */
    public static void putSessionFlag(Long doctorId, Long patientId, Long sessionId, Date consultTime) {
        log.info("会话统计信息标识,doctorId={},patientId={},sessionId={},consultTime={}",doctorId,patientId,sessionId,consultTime);
        String sessionFlagKey = PatientIntelligentLabel.getSessionFlagkKey(doctorId);
        String sessionTimeKey = PatientIntelligentLabel.getSessionTimekKey(doctorId);
        String sessionCheckKey = PatientIntelligentLabel.getSessionCheckKey();
        if (RedisUtil.hashOps().hexist(sessionCheckKey, sessionId + "")) {
            return;
        }
        RedisUtil.hashOps().hset(sessionCheckKey, sessionId + "", sessionId + "");
        RedisUtil.hashOps().hincrby(sessionFlagKey, patientId + "", 1L);
        RedisUtil.hashOps().hset(sessionTimeKey, patientId + "", DateUtil.formatDate(consultTime, DateUtil.DATE_FORMAT_CN));
    }

}
