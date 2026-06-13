package com.drstrong.health.message.service.sms.template;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.CureConsultTypeEnum;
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
 * @Create 2025/12/11 15:51
 * @ClassName: ConsultReservationTimeDoctorNoticeNew
 * @Description : 咨询将在5分钟后开始，提醒医生咨询即将开始（10096）
 */
@Service
@Slf4j
public class ConsultReservationTimeDoctorNoticeNew implements SmsTemplateService {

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
        log.info("ConsultReservationTimeDoctorNoticeNew 短信模版参数处理入参，data:{}", Arrays.toString(data));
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
        // 视频咨询判断一下是否在视频中，在的话不发送
        if (ObjectUtil.equals(CureConsultTypeEnum.VIDEO_CONSULTATION.getValue(), reservationInfoResponse.getConsultType())
                && ObjectUtil.equals(1, reservationInfoResponse.getCommunicationStatus())) {
            log.error("[短信模版参数处理]--当前视频咨询已视频，不发送短信");
            throw new RuntimeException("[短信模版参数处理]--当前视频咨询已视频，不发送短信");
        }
        // 该模版，倒数第三位位是链接处理，倒数第二位是来源信息，最后一位是特殊业务字段，前几位都需要进行敏感参数校验
        for (int i = 0; i < data.length - 3; i++) {
            if (ObjectUtil.isNotNull(data[i])) {
                data[i] = smsUtil.sanitizeName(data[i]);
            }
        }
        // 链接处理（长链接转换成短链接）【将对应的业务ID给转换成链接，用于后续解析】
        String beforeEncryption = data[data.length - 1];
        String afterEncryption = smsUtil.getShortLink(beforeEncryption);
        // 短链接转换成长链接映射存入Redis缓存(默认过期时间30天)
        redisUtils.set(SmsConstant.SMS_SHORT_URL_BD + afterEncryption, beforeEncryption, SmsConstant.FAILURE_TIME);
        // 拼接短链接（实际发送短信链接）该短信需要跳转到医生端，赋值对应的s和key
        data[data.length - 2] = String.format(smsProperties.getDoctorAppParamBaseUrl(), data[data.length - 2], afterEncryption);
        log.info("ConsultReservationTimeDoctorNoticeNew 短信模版参数处理结果，data:{}", Arrays.toString(data));
        return Arrays.copyOf(data, data.length - 1);
    }
}
