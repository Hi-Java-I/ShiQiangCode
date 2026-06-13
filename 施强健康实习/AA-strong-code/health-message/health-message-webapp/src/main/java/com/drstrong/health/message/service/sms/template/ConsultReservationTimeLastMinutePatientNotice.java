package com.drstrong.health.message.service.sms.template;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.message.util.SmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * @Author Zan
 * @Create 2025/11/27 17:24
 * @ClassName: ConsultReservationTimeLastMinutePatientNotice
 * @Description : 电话咨询最后1min，通知患者
 */
@Service
@Slf4j
public class ConsultReservationTimeLastMinutePatientNotice implements SmsTemplateService {

    @Resource
    private SmsUtil smsUtil;

    @Override
    public String[] templateParameterHandling(String[] data) {
        log.info("ConsultReservationTimeLastMinutePatientNotice 短信模版参数处理入参，data:{}", Arrays.toString(data));
        // 基本参数校验，进行敏感参数校验
        if (ArrayUtil.isEmpty(data)) {
            log.error("[短信模版参数处理]--参数为空");
            throw new RuntimeException("[短信模版参数处理]--参数为空");
        }
        // 都需要进行敏感参数校验
        for (int i = 0; i < data.length; i++) {
            if (ObjectUtil.isNotNull(data[i])) {
                data[i] = smsUtil.sanitizeName(data[i]);
            }
        }
        log.info("ConsultReservationTimeLastMinutePatientNotice 短信模版参数处理结果，data:{}", Arrays.toString(data));
        return data;
    }
}
