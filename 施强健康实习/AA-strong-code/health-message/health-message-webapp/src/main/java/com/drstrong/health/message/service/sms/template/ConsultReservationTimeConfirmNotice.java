package com.drstrong.health.message.service.sms.template;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.utils.SmsCommonUtil;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.message.properties.SmsProperties;
import com.drstrong.health.message.util.SmsUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * @Author Zan
 * @Create 2025/11/17 21:02
 * @ClassName: ConsultReservationTimeConfirmNotice
 * @Description : 电话咨询时间已确认（第一次）10087
 */
@Service
@Slf4j
public class ConsultReservationTimeConfirmNotice implements SmsTemplateService {

    @Resource
    private SmsUtil smsUtil;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private SmsProperties smsProperties;

    @Override
    public String[] templateParameterHandling(String[] data) {
        log.info("ConsultReservationTimeConfirmNotice 短信模版参数处理入参，data:{}", Arrays.toString(data));
        // 基本参数校验，进行敏感参数校验
        if (ArrayUtil.isEmpty(data)) {
            log.error("[短信模版参数处理]--参数为空");
            throw new RuntimeException("[短信模版参数处理]--参数为空");
        }
        // 该模版，最后一位是链接处理，前几位都需要进行敏感参数校验
        for (int i = 0; i < data.length - 1; i++) {
            if (ObjectUtil.isNotNull(data[i])) {
                data[i] = smsUtil.sanitizeName(data[i]);
            }
        }
        // 该模版里面有加密参数，需要进行解密
        String confirmTimeParam = data[2];
        String confirmTime = SmsCommonUtil.decodeParam(confirmTimeParam);
        data[2] = confirmTime;
        // 链接处理（长链接转换成短链接）
        String beforeEncryption = data[data.length - 1];
        String afterEncryption = smsUtil.getShortLink(beforeEncryption);
        // 短链接转换成长链接映射存入Redis缓存(默认过期时间30天)
        redisUtils.set(SmsConstant.SMS_SHORT_URL_BD + afterEncryption, beforeEncryption, SmsConstant.FAILURE_TIME);
        // 拼接短链接（实际发送短信链接）
        data[data.length - 1] = smsProperties.getWechatProgramParamBaseUrl() + afterEncryption + "&t=1";
        log.info("ConsultReservationTimeConfirmNotice 短信模版参数处理结果，data:{}", Arrays.toString(data));
        return data;
    }
}
