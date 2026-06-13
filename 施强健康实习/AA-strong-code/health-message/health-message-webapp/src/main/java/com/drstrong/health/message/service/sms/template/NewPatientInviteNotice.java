package com.drstrong.health.message.service.sms.template;

import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.message.properties.SmsProperties;
import com.drstrong.health.message.util.SmsUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/5/15 16:27
 * @ClassName: NewPatientInviteNotice
 * @Description : 新患者邀请就诊（通知患者进行线上就诊）（10071）
 */
@Service
public class NewPatientInviteNotice implements SmsTemplateService {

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
        //存入Redis缓存(默认过期时间30天)
        redisUtils.set(SmsConstant.SMS_SHORT_URL_BD + afterEncryption, beforeEncryption, SmsConstant.FAILURE_TIME);
        data[1] = smsProperties.getWechatProgramParamBaseUrl() + afterEncryption;
        return data;
    }
}
