package com.drstrong.health.message.service.sms.template;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.message.util.SmsUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 患者就诊通知（10051）
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/6/10
 */
@Service
public class PatientNotice implements SmsTemplateService {


    @Autowired
    private SmsUtil smsUtil;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public String[] templateParameterHandling(String[] data) {
        String beforeEncryption = data[2];
        //url链接 长链接-》短链接
        String afterEncryption = smsUtil.getShortLink(data[2]);
        //存入Redis缓存(默认过期时间30天)
        redisUtils.set(SmsConstant.SMS_SHORT_URL_BD + afterEncryption, beforeEncryption, SmsConstant.FAILURE_TIME);
        data[2] = StrUtil.SLASH + afterEncryption;
        return data;
    }
}
