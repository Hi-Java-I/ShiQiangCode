package com.drstrong.health.message.service.sms.template;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.message.properties.SmsProperties;
import com.drstrong.health.message.util.SmsUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Description : 医生接诊，提醒患者新模板 原10066，现10080
 */
@Service
public class DoctorConsultNotice implements SmsTemplateService {

    @Resource
    private SmsUtil smsUtil;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private SmsProperties smsProperties;

    @Override
    public String[] templateParameterHandling(String[] data) {
        String[] resultData = new String[3];
        String hospitalName = data[0];
        hospitalName = hospitalName.replaceAll("（.*?）", "").replaceAll("\\(.*?\\)", "");
        if (StrUtil.isNotBlank(hospitalName)){
            if (hospitalName.endsWith("医院")) {
                hospitalName = hospitalName.substring(0, hospitalName.length() - 2);
            }
        }
        if (hospitalName.length() > 20) {
            hospitalName = hospitalName.substring(0, 20);
        }
        String doctorName = data[1];
        String resultDoctorName = smsUtil.sanitizeName(doctorName);
        String beforeEncryption = data[2];
        //url链接 长链接-》短链接
        String afterEncryption = smsUtil.getShortLink(data[2]);
        //存入Redis缓存(默认过期时间30天)
        redisUtils.set(SmsConstant.SMS_SHORT_URL_BD + afterEncryption, beforeEncryption, SmsConstant.FAILURE_TIME);
        data[2] = smsProperties.getWechatProgramParamBaseUrl() + afterEncryption + " ";
        data[0] = hospitalName;
        data[1] = resultDoctorName;
        return data;
    }
}
