package com.drstrong.health.third.party.verify.huawei.service;


import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.model.verify.enums.IdCardVerifyCodeEnum;
import com.drstrong.health.third.party.model.verify.huawei.request.IDCardOcrRequest;
import com.drstrong.health.third.party.model.verify.huawei.response.HuaweiCloudResponse;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.drstrong.health.third.party.util.ConverUtils;
import com.drstrong.health.third.party.verify.huawei.remote.HuaweiCloudApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author zkp
 */
@Slf4j
@Service
public class HuaweiCloudServicePlus {


    @Resource
    private HuaweiCloudApi huaweiCloudApi;


    @Value("${idCard.ocr.limit:3}")
    private Integer DAY_LIMIT_TIMES;


    public static final String REDIS_PRE_IDCARD_OCR = "USER:REALAUTH:";


    public static final String DATE_FORMAT = "yyyy-MM-dd";

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private SystemAlarmProducer systemAlarmProducer;


    public Result idCardOcr(Long userId, String idCardUp, String idCardDown){
        double maxTimes = redisUtils.hincr(REDIS_PRE_IDCARD_OCR + "huawei_api_limit_idCard_ocr",
                getCurrentFormatDate() + "_" + userId,
                1L);
        if (maxTimes > DAY_LIMIT_TIMES) {
            Result<Object> failed = Result.failed(IdCardVerifyCodeEnum.ID_CARD_INFO_LIMIT);
            failed.code(IdCardVerifyCodeEnum.ERROR_POPUP.getCode());
            return failed;
        }
        Result result = null;
        try {
            result = huaweiCloudApi.idCardVerificationOcr(idCardUp, idCardDown);
        } catch (BusinessException e) {
            log.error("调用华为OCR Exception userId:{}", userId, e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.HUAWEI_CLOUD.getValue(), "华为云身份认证", userId.toString(), e.getMessage());
        }
        return result;
    }




    public Result<HuaweiCloudResponse.IdCard> idCardOcr(MultipartFile idCardUpFile){

        Result result = null;
        try {
            result = huaweiCloudApi.idCardVerificationOcr(idCardUpFile);
        } catch (BusinessException e) {
            log.error("调用华为OCR Exception userId:{}", e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.HUAWEI_CLOUD.getValue(), "华为云身份认证", null, e.getMessage());
        }
        return result;
    }



    /**
     * 得到当前系统日期并转化为字符串：系统默认显示格式
     * @return 系统默认日期显示格式 10位字符串
     */
    public static String getCurrentFormatDate() {
        Date date = new Date(System.currentTimeMillis());
        SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_FORMAT);
        return dateFormat.format(date);
    }

}
