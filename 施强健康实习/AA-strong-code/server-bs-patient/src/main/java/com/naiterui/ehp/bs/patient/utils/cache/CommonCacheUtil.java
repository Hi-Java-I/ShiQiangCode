package com.naiterui.ehp.bs.patient.utils.cache;

import java.util.Date;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.vo.CodeVO;

/**
 * 缓存工具类 处理一些零散的缓存。
 * 注:所有拼接缓存key的操作必须附带患者端缓存前缀 PatientConstant.REDIS_PRE_PT

 * @version 2015年7月15日 上午11:25:30 by Amber
 */
public class CommonCacheUtil {
    /**
     * <短信验证码默认缓存时长：10分钟>
     */
    private static final int SMS_CODE_DEFAULT_TIMEOUT = 60 * 10;

    /**
     * <短信验证码相关信息缓存前缀>
     */
    private static final String SMS_CODE_KEY = PatientConstant.REDIS_PRE_PT + "sms_code_";

    /**
     * <手机号验证码次数缓存前缀>
     */
    private static final String SMS_CODE_TIMES_KEY = PatientConstant.REDIS_PRE_PT + "sms_code_times_";

    /**
     * <验证码发送时间戳缓存key前缀>
     */
    private static final String SMS_CODE_TIMESTAMP = PatientConstant.REDIS_PRE_PT + "sms_timestamp_";

    // -------------------------- 单日次数上限控制
    /**
     * <按类型获取电话号码验证码次数缓存key>
     * <详细描述>
     * @param phone
     * @param type 0：添加手机号；1：修改手机号
     * @param date TODO
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年9月28日 下午4:44:22 by Amber
     */
    public static String getPhoneCodeTimesKey(String phone, int type, String date) {
        return SMS_CODE_TIMES_KEY + date + "_" + type + "_" + phone;
    }

    // ---------------------------- CODE INFO ----------------------------//
    /**
     * 根据短信业务获取手机号验证码缓存key
     * @param type 业务类型
     * @param phone 电话号码
     */
    private static String getPhoneCodeKey(int type, String phone) {
        return SMS_CODE_KEY + type + "_" + phone;
    }

    /**
     * <添加验证码至redis>
     * <详细描述>
     * @param type 验证码类型
     * @param phone 电话
     * @param code 验证码
     * @param timeout 超时时长，可为空，默认时长10分钟
     * @return void <返回值描述>
     * @History 2015年7月15日 上午11:33:03 by Amber
     */
    public static void setCodeToRedis(int type, String phone, String code, Integer timeout) {

        // 验证码更新，生成时间，有效期同步更新
        // 有效时长
        int effectiveTime = timeout == null ? SMS_CODE_DEFAULT_TIMEOUT : timeout;
        CodeVO codeVO = new CodeVO();
        codeVO.setCode(code);
        codeVO.setCreatedAt(new Date());
        RedisUtil.valueOps().set(getPhoneCodeKey(type, phone), codeVO, effectiveTime);

        // 缓存验证码时间戳
        RedisUtil.valueOps().set(getCodeTimestampKey(type, phone), new Date(), PatientConstant.SMS_FREQUENCY);
    }

    /**
     * <更新验证码有效期>
     * @param type
     * @param phone
     * @param timeout void <返回值描述>
     * @Throws 异常信息
     * @History 2015年11月14日 下午4:05:21 by Amber
     */
    public static void updateCodeEffectiveTime(int type, String phone, Integer timeout) {
        // 有效时长
        int effectiveTime = timeout == null ? SMS_CODE_DEFAULT_TIMEOUT : timeout;
        CodeVO codeVO = getCodeInfoFromRedis(type, phone);
        RedisUtil.valueOps().set(getPhoneCodeKey(type, phone), codeVO, effectiveTime);

        // 缓存验证码时间戳
        RedisUtil.valueOps().set(getCodeTimestampKey(type, phone), new Date(), PatientConstant.SMS_FREQUENCY);
    }

    /**
     * <缓存获取验证码信息>
     * @param type
     * @param phone
     * @return Map<String,Object> <返回值描述>
     * @Throws 异常信息
     * @History 2015年11月14日 下午3:48:10 by Amber
     */
    public static CodeVO getCodeInfoFromRedis(int type, String phone) {
        return (CodeVO) RedisUtil.valueOps().getObject(getPhoneCodeKey(type, phone));
    }

    /**
     * <redis获取手机验证码>
     * <详细描述>
     * @param type
     * @param phone 电话
     * @return String <返回值描述>
     * @History 2015年7月15日 上午11:33:25 by Amber
     */
    public static String getCodeFromRedis(int type, String phone) {
        CodeVO codeVO = getCodeInfoFromRedis(type, phone);
        return codeVO == null ? null : codeVO.getCode();
    }

    // ------------------------------ CODE INFO ---------------------------------//
    /**
     * <获取手机号指定类型验证码发送时间缓存key>
     * <有效期60秒>
     * @param type
     * @param phone
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年9月30日 下午4:04:45 by Amber
     */
    public static String getCodeTimestampKey(int type, String phone) {
        return SMS_CODE_TIMESTAMP + type + "_" + phone;
    }

    /**
     * 金数据量表表单缓存key
     * CommonCacheUtil.getScaleFormKey()
     * @author wangchuan
     * @Date 2018年6月28日
     * @since V2.19.0
     * @param formId
     * @return
     */
    public static String getScaleFormKey(final String formId) {
        return PatientConstant.REDIS_PRE_PT + "form|" + formId;
    }
}
