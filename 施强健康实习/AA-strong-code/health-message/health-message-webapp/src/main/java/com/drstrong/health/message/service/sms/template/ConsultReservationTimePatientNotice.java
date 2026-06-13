package com.drstrong.health.message.service.sms.template;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import com.drstrong.health.message.remote.CureConsultFeignPlus;
import com.drstrong.health.message.util.SmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * @Author Zan
 * @Create 2025/11/17 21:04
 * @ClassName: ConsultReservationTimePatientNotice
 * @Description : 电话确认时间前5分钟，通知患者（10089）
 */
@Service
@Slf4j
public class ConsultReservationTimePatientNotice implements SmsTemplateService {

    @Resource
    private SmsUtil smsUtil;

    @Resource
    private CureConsultFeignPlus cureConsultFeign;

    @Override
    public String[] templateParameterHandling(String[] data) {
        log.info("ConsultReservationTimePatientNotice 短信模版参数处理入参，data:{}", Arrays.toString(data));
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
        // 该模版，最后一位是链接处理，前几位都需要进行敏感参数校验
        for (int i = 0; i < data.length - 2; i++) {
            if (ObjectUtil.isNotNull(data[i])) {
                data[i] = smsUtil.sanitizeName(data[i]);
            }
        }
        log.info("ConsultReservationTimePatientNotice 短信模版参数处理结果，data:{}", Arrays.toString(data));
        return Arrays.copyOf(data, data.length - 1);
    }
}
