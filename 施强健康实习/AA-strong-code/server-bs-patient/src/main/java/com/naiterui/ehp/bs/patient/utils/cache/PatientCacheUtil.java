package com.naiterui.ehp.bs.patient.utils.cache;

import cn.hutool.core.date.DateUtil;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Date;

/**
 * <患者缓存处理>
 * 注:所有拼接缓存key的操作必须附带患者端缓存前缀 PatientConstant.REDIS_PRE_PT
 *
 * @version 2015年7月15日 下午5:45:17 by Amber
 */
public class PatientCacheUtil {

    /**
     * <新患者个人信息缓存生命周期（天）>
     * Ps.redis保存信息时间存储格式为：yyyy-MM-dd,所以要求周期3天，用4天适配定时器与保存真实时间点交叉
     */
    public static final int PATIENT_NEW_USERS_DURARION = 3;

    /**
     * 设备号前缀
     */
    public static final String PT_DSN = CommonConstant.REDIS_PRE_PT + "device_sn_";

    /**
     * redis key:登陆成功的token key
     */
    public static final String PATIENT_LOGIN_TOKEN_KEY = CommonConstant.REDIS_PRE_PT + "login_token_";

    /**
     * 患者账号状态前缀
     */
    public static final String PATIENT_ACCOUNT_KEY = "naiteruipatiert|dispatiert";
    /**
     * 患者被
     */
    public static final String PATIENT_CUSTOM_NUMBER = "naiterui-pt|custom_number_";

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientCacheUtil.class);
    /**
     * <我的医生缓存前缀>
     */
    // private static String MY_DOCTORS = PatientConstant.REDIS_PRE_PT +
    // "my_doctors_";

    /**
     * <医生总粉丝数缓存前缀>
     */
    // private static final String DOCTOR_TOTAL_FANS =
    // PatientConstant.REDIS_PRE_PT + "total_fans_";
    /**
     * <医生好评总数缓存前缀>
     */
    // private static final String DOCTOR_TOTAL_PRAISES =
    // PatientConstant.REDIS_PRE_PT + "total_praises_";

    /**
     * <新增粉丝缓存前缀>
     */
    // private static final String DOCTOR_NEW_FANS_NUM =
    // PatientConstant.REDIS_PRE_PT + "doctor_new_fans_";

    /**
     * <新增好评缓存前缀>
     */
    // private static final String DOCTOR_NEW_PRAISE_NUM =
    // PatientConstant.REDIS_PRE_PT + "doctor_new_praise_";

    /**
     * <最新私人医生缓存前缀>
     */
    private static final String PATIENT_NEW_PERSONAL_DOCTOR = PatientConstant.REDIS_PRE_PT + "new_personal_doctor_";

    /**
     * <所有新患者缓存key>
     */
    private static final String PATIENT_NEW_USERS_KEY = PatientConstant.REDIS_PRE_PT + "new_patients";

    /**
     * <新患者个人信息缓存前缀>
     */
    private static final String NEW_PATIENT_INFO_KEY = PATIENT_NEW_USERS_KEY + "_";

    /**
     * 获取患者最新私人医生缓存key
     * PatientCacheUtil.getNewPersonalDoctorKey()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月11日 </P>
     *
     * @param patientId
     *
     * @return
     */
    private static String getNewPersonalDoctorKey(Long patientId) {
        return PATIENT_NEW_PERSONAL_DOCTOR + patientId;
    }

    /**
     * 更新患者最新私人医生缓存
     * PatientCacheUtil.addPatientNewPersonalDoctor()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月11日 </P>
     *
     * @param patientId
     * @param doctorVo
     */
    public static void addPatientNewPersonalDoctorToRedis(Long patientId, DoctorVO doctorVo) {
        // 私人医生相关基本信息数据可能变更，暂定 缓存周期：24H
        RedisUtil.valueOps().set(getNewPersonalDoctorKey(patientId), doctorVo, 24 * 60 * 60);
    }

    /**
     * 追加新患者
     * PatientCacheUtil.appendNewPatientsKeyToRedis()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月16日 </P>
     *
     * @param patientId
     */
    public static void appendNewPatientsKeyToRedis(Long patientId) {
        RedisUtil.setOps().sadd(PATIENT_NEW_USERS_KEY, getNewPatientInfoKey(patientId));
    }

    /**
     * 患者激活，从新患者缓存中去除
     * PatientCacheUtil.removeNewPatientsKeyFromRedis()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月17日 </P>
     *
     * @param patientId
     */
    private static void removeNewPatientsKeyFromRedis(Long patientId) {
        RedisUtil.setOps().srem(PATIENT_NEW_USERS_KEY, getNewPatientInfoKey(patientId));
    }

    /**
     * 获取新患者信息缓存key
     * PatientCacheUtil.getNewPatientInfoKey()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月16日 </P>
     *
     * @param patientId
     *
     * @return
     */
    public static String getNewPatientInfoKey(Long patientId) {
        return NEW_PATIENT_INFO_KEY + patientId;
    }

    /**
     * 添加新患者信息到redis
     * PatientCacheUtil.setNewPatientInfoToRedis()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月16日 </P>
     *
     * @param patientId
     * @param info
     */
    public static void addNewPatientInfoToRedis(Long patientId, Map<String, String> info) {
        RedisUtil.hashOps().hmset(getNewPatientInfoKey(patientId), info);
    }

    /**
     * 患者激活，删除缓存信息
     * PatientCacheUtil.removeNewPatientInfoFromRedis()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月17日 </P>
     *
     * @param patientId
     */
    public static void removeNewPatientInfoFromRedis(Long patientId) {
        RedisUtil.keyOps().delete(getNewPatientInfoKey(patientId));
        // 从key集合中删除患者的缓存key
        removeNewPatientsKeyFromRedis(patientId);
    }

    /**
     * 更新新患者最新绑定医生信息
     * PatientCacheUtil.updateNewPatientDoctor()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月16日 </P>
     *
     * @param patientId
     * @param doctorName
     */
    public static void updateNewPatientDoctor(Long patientId, String doctorName) {
        try {
            // 判断新患者信息是否已失效（已完善个人资料、已完成三次提醒）
            if (RedisUtil.keyOps().existsKey(getNewPatientInfoKey(patientId))) {
                RedisUtil.hashOps().hset(getNewPatientInfoKey(patientId), "doctor", doctorName);
            }
        } catch (Exception e) {
            LOGGER.error("************ update new patient redis error。patientId {}, doctorName {}", patientId, doctorName, e);
        }
    }

    /**
     * 获取新患者信息key缓存集合(set)
     * PatientCacheUtil.getNewPatientsKeySetFromRedis()<BR>
     * <P>Author : Gaoll </P>
     * <P>Date : 2015年9月25日 </P>
     *
     * @return
     */
    public static Set<String> getNewPatientsKeySetFromRedis() {
        return RedisUtil.setOps().smembers(PATIENT_NEW_USERS_KEY);
    }

    /**
     * 获取新增患者信息
     * PatientCacheUtil.getNewPatientInfoFromRedis()<BR>
     *
     * @param patientInfoKey <P>Author : Gaoll </P>
     *                       <P>Date : 2015年9月25日 </P>
     *
     * @return
     */
    public static Map<String, String> getNewPatientInfoFromRedis(String patientInfoKey) {
        String[] paramStrs = new String[]{ "userid", "openid", "ctime" };
        List<String> patientInfoList = RedisUtil.hashOps().hmget(patientInfoKey, paramStrs);
        Map<String, String> patientInfoMap = new HashMap<>();
        for (int i = 0; i < paramStrs.length; i++) {
            patientInfoMap.put(paramStrs[i], patientInfoList.get(i));
        }
        return patientInfoMap;
    }

    /**
     * 判断是否可以发客服消息
     * @param openId
     * @return
     */
    public static Boolean isOnActive(String openId) {
        //客服消息是否激活校验
        boolean onActive = RedisUtil.keyOps().existsKey(CommonConstant.CONSULT_PATIENT_ACTIVE + openId);
        //统计医生发给患者多少次
        String customNumberKey = PatientCacheUtil.PATIENT_CUSTOM_NUMBER + openId;
        if (onActive) {
            //如果发送次数大于20,则用模板
            String customNumber = RedisUtil.valueOps().getString(customNumberKey);
            if (StringUtils.isNotEmpty(customNumber)) {
                onActive = Integer.valueOf(customNumber) < 20;
            }
            if (RedisUtil.keyOps().existsKey(customNumberKey)) {
                RedisUtil.keyOps().incr(customNumberKey);
            } else {
                RedisUtil.valueOps().set(customNumberKey, String.valueOf(1),48 * 60 * 60);
            }
        } else {
            RedisUtil.keyOps().delete(customNumberKey);
        }

        return onActive;
    }
    
    public static String getPatientLoginDeviceSnKey(Long patientId) {
        return PT_DSN + patientId;
    }

    /**
     * redis key 实名认证开关
     */
    public static String RDS_KEY_USER_AUTH_SWITCH = CommonConstant.REDIS_PRE_PT + "user_auth_switch";

    /**
     * redis key 实名认证限制次数
     */
    public static String RDS_KEY_USER_AUTH_LIMIT = CommonConstant.REDIS_PRE_PT + "user_auth_limit";


    public static String PATIENT_REGISTER_DOCTOR_ID = "PATIENT:doctor_id_";

    public static String PATIENT_REGISTER_OPEN_ID = "PATIENT:open_id_";

    public static String PATIENT_REGISTER_AGENCY_ID = "PATIENT:agency_id_";

    /**
     * redis key 老患者复诊日当日24小时之内只推送一次补充诊疗记录卡片
     */
    public static String OLD_PATIENT_SEND_INVITE_PRE = "PATIENT:send_invite_key_";

    /**
     * redis key 老患者复诊日当日24小时之内只推送一次补充诊疗记录公众号
     */
    public static String OLD_PATIENT_SEND_UPLOAD = "PATIENT:send_invite_upload_key_";

    /**
     * redis key 防抖规范，避免短时间多次生成扫码发送卡片
     */
    public static String PATIENT_SEND_INVITE_AVOID_MULTIPLE_DIS = "PATIENT:send_invite_avoid_multiple_dis_key_";

    /**
     * redis key 新患者有效扫码信息处理
     */
    public static String NEW_PATIENT_EFFECTIVE_SCAN = "PATIENT:effective_scan_key_";

    /**
     * redis key 新患者有效扫码信息处理
     */
    public static String NEW_PATIENT_EFFECTIVE_SCAN_VALUE = "canBeInitScan";

    /**
     * redis key 推送补充诊疗记录卡片
     */
    public static String PUSH_SUPPLEMENT_MEDICAL_RECORD = "PATIENT:push_supplement_medical_record_key:%d:%d:%d";

    public static final int PUSH_SUPPLEMENT_MEDICAL_RECORD_FIRST_TIMES = 1;

    public static final int PUSH_SUPPLEMENT_MEDICAL_RECORD_SECOND_TIMES = 2;

    /**
     * 创建ai补充诊疗记录场景缓存key
     */
    private static final String AI_AGENT_SUPPLEMENT_MEDICAL_RECORD_KEY = "PATIENT:AI:AGENT:%s:%s:%s";

    public static String getAiAgentSupplementMedicalRecordKey(String sceneCode, String ucPatientId, String ucDoctorId) {
        return String.format(AI_AGENT_SUPPLEMENT_MEDICAL_RECORD_KEY, sceneCode, ucPatientId, ucDoctorId);
    }

    /**
     * 新患者有效扫码信息处理生命周期（秒）
     */
    public static int getEffectiveScanDurarion() {
        Date now = new Date(); // 当前时间
        Date endOfDay = DateUtil.endOfDay(now); // 当天的24:00:00
        return (int) ((endOfDay.getTime() - now.getTime()) / 1000); // 计算秒数
    }

}
