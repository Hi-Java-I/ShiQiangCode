package com.drstrong.health.message.service.sms.template;

import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.message.properties.SmsProperties;
import com.drstrong.health.message.util.SmsUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/5/14 15:03
 * @ClassName: PatientTreatmentPlanNotice
 * @Description : 患者查看治疗方案（10070）
 */
@Service
public class PatientTreatmentPlanNotice implements SmsTemplateService {

    @Resource
    private SmsUtil smsUtil;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private SmsProperties smsProperties;

    @Override
    public String[] templateParameterHandling(String[] data) {
        String doctorName = data[0];
        String resultDoctorName = smsUtil.sanitizeName(doctorName);
        data[0] = resultDoctorName;
        String beforeEncryption = data[1];
        //url链接 长链接-》短链接
        String afterEncryption = smsUtil.getShortLink(data[1]);
        int expireDay = Integer.parseInt(data[2]);
        //存入Redis缓存(过期时间h天)
        redisUtils.set(SmsConstant.SMS_SHORT_URL_BD + afterEncryption, beforeEncryption, (long) expireDay * 24 * 60 * 60);
        data[1] = smsProperties.getWechatProgramParamBaseUrl() + afterEncryption + " ";
        return data;
    }
}
