package com.drstrong.health.message.service.sms.template;

import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.message.properties.SmsProperties;
import com.drstrong.health.message.util.SmsUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author Zan
 * @Create 2025/5/26 15:25
 * @ClassName: PatientMedicationAdviceNotice
 * @Description : 患者查看用药建议或治疗方案（10072 + 10073）
 */
@Service
public class WomenReachNotice implements SmsTemplateService{

    @Resource
    private SmsUtil smsUtil;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private SmsProperties smsProperties;

    @Override
    public String[] templateParameterHandling(String[] data) {
        //参数p=7&source=126&act=7&org=160
        //将p=7&source=126&act=7&org=160转为短链
        String beforeEncryption = data[2];
        //url链接 长链接-》短链接
        String afterEncryption = smsUtil.getShortLink(data[2]);
        //存入Redis缓存(默认过期时间30天)
        redisUtils.set(SmsConstant.SMS_SHORT_URL_BD + afterEncryption, beforeEncryption, SmsConstant.NINETY_FAILURE_TIME);
        data[2] = smsProperties.getWechatProgramParamBaseUrl() + afterEncryption + " ";
        //https://wx.drstrong.cn/test4/link.html?p=7&source=126&act=7&org=160
        //https://wx.drstrong.cn/link.html?p=7&source=126&act=7&org=160
        return data;
    }
}
