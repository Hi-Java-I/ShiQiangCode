package com.drstrong.health.message.service.sms.template;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.message.properties.SmsProperties;
import com.drstrong.health.message.remote.CureConsultFeignPlus;
import com.drstrong.health.message.util.SmsUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * @Author Zan
 * @Create 2025/11/17 21:05
 * @ClassName: ConsultReservationTimeDoctorNotice
 * @Description : 电话确认时间前5分钟，通知医生（10090）
 */
@Deprecated
@Service
@Slf4j
public class ConsultReservationTimeDoctorNotice implements SmsTemplateService {

    @Resource
    private SmsUtil smsUtil;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private SmsProperties smsProperties;

    @Resource
    private CureConsultFeignPlus cureConsultFeign;

    @Override
    public String[] templateParameterHandling(String[] data) {
        log.info("ConsultReservationTimeDoctorNotice 短信模版参数处理入参，data:{}", Arrays.toString(data));
        // 基本参数校验，进行敏感参数校验
        if (ArrayUtil.isEmpty(data)) {
            log.error("[短信模版参数处理]--参数为空");
            throw new RuntimeException("[短信模版参数处理]--参数为空");
        }
        // 校验
        String consultIdStr = data[data.length - 1];
        if (StrUtil.isEmpty(consultIdStr)) {
            log.error("[短信模版参数处理]--参数为空");
            throw new RuntimeException("[短信模版参数处理]--参数为空");
        }
        ConsultReservationInfoResponse reservationInfoResponse = cureConsultFeign.getConsultReservationInfoByConsultId(Long.valueOf(consultIdStr));
        if (ObjectUtil.isNull(reservationInfoResponse) || ObjectUtil.notEqual(reservationInfoResponse.getConsultStatus(), 1)) {
            // 咨询不存在 or 不在进行中
            log.error("[短信模版参数处理]--咨询不存在 or 不在进行中");
            throw new RuntimeException("[短信模版参数处理]--咨询不存在 or 不在进行中");
        }
        // 该模版，倒数第二位位是链接处理，最后一位是特殊业务字段，前几位都需要进行敏感参数校验
        for (int i = 0; i < data.length - 2; i++) {
            if (ObjectUtil.isNotNull(data[i])) {
                data[i] = smsUtil.sanitizeName(data[i]);
            }
        }
        // 链接处理（长链接转换成短链接）
        String beforeEncryption = data[data.length - 2];
        String afterEncryption = smsUtil.getShortLink(beforeEncryption);
        // 短链接转换成长链接映射存入Redis缓存(默认过期时间30天)
        redisUtils.set(SmsConstant.SMS_SHORT_URL_BD + afterEncryption, beforeEncryption, SmsConstant.FAILURE_TIME);
        // 拼接短链接（实际发送短信链接）; t=2为了区分短链接跳转到医生端，而不是患者端小程序
        data[data.length - 2] = smsProperties.getWechatProgramParamBaseUrl() + afterEncryption + "&t=2";
        log.info("ConsultReservationTimeDoctorNotice 短信模版参数处理结果，data:{}", Arrays.toString(data));
        return Arrays.copyOf(data, data.length - 1);
    }
}
