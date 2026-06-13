package com.drstrong.health.user.service.sms;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.constants.SmsCacheConstants;
import com.drstrong.health.user.enums.SmsActionEnum;
import com.drstrong.health.user.enums.SmsResultEnum;
import com.drstrong.health.user.properties.sms.SmsProperties;
import com.drstrong.health.user.service.verify.PhoneVerify;
import com.drstrong.health.user.service.verify.SignVerify;
import com.drstrong.health.user.service.verify.VerifyContainer;
import com.drstrong.health.user.utils.DateUtils;
import com.drstrong.health.user.utils.SmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public abstract class ISmsService {

    private static final Integer DELTA = 1;
    // todo 单个IP发送次数限制
    @Autowired
    private SmsProperties smsProperties;
    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private SmsUtil smsUtil;

    public Result<Void> sendCode(String mobile, Integer actionType, Long t, String sign){
        VerifyContainer smsVerifyContainer = new VerifyContainer();

        IBaseResult result = smsVerifyContainer.addStrategy(new PhoneVerify(mobile))
                .addStrategy(new SignVerify(mobile, actionType, t, sign))
                .exec();

        if (ResultStatus.isFailed(result)) {
            return Result.failed(result);
        }

        String code = CharSequenceUtil.EMPTY;
        // 保存每次生成的验证码有效期为10分钟，如果用户10分钟内获取，则返回同一个验证码
        String cacheKey = SmsCacheConstants.getCacheKey(smsCacheKeyFactory(actionType), mobile);

        if (redisUtils.hasKey(cacheKey)) {
            code = (String) redisUtils.get(cacheKey);
        }

        try {
            if (redisUtils.hasKey(SmsCacheConstants.getCacheKey(SmsCacheConstants.PHONE_SEND_TIME_KEY, mobile))) {
                log.info("发送验证码两次间隔小于1分钟,电话为phoneNum=" + mobile);
                return Result.failed(SmsResultEnum.SMS_PHONE_MAX_FREQUENCY);
            }
            // 验证码存放10分钟
            if (CharSequenceUtil.isEmpty(code)) {
                code = smsUtil.generateSmsCode();
                redisUtils.set(cacheKey, code, smsProperties.getValidateTime());
            }
            // 验证码发送时间间隔
            redisUtils.set(SmsCacheConstants.getCacheKey(SmsCacheConstants.PHONE_SEND_TIME_KEY, mobile), CharSequenceUtil.EMPTY, smsProperties.getSendInterval());
            // 统计当天发送量,如果发送key不存在，则删除以前统计量，否则在原统计量上激增
            if (!redisUtils.hasKey(SmsCacheConstants.getCacheKey(SmsCacheConstants.PHONE_DAY_SEND_COUNT_KEY, mobile))) {
                redisUtils.del(SmsCacheConstants.getCacheKey(SmsCacheConstants.PHONE_SEND_COUNT_KEY, mobile));
                redisUtils.set(SmsCacheConstants.getCacheKey(SmsCacheConstants.PHONE_DAY_SEND_COUNT_KEY, mobile), CharSequenceUtil.EMPTY, DateUtils.getDayOfSecond());
            }
            // 验证码发送总次数统计
            long count = redisUtils.incr(SmsCacheConstants.getCacheKey(SmsCacheConstants.PHONE_SEND_COUNT_KEY, mobile), DELTA);
            if (count > smsProperties.getSendMaxCount()) {
                log.info("当天发送验证码次数已经超过10次，电话为phoneNum=" + mobile);
                return Result.failed(SmsResultEnum.SMS_PHONE_MAX_COUNT);
            }
        } catch (Exception e) {
            log.error("向redis存放患者验证码失败,mobile=" + mobile);
            return Result.failed(ResultStatus.FAIL);
        }

        // 调用远程接口，发送验证码
        try {
            smsUtil.sendSms(mobile, smsProperties.getLoginTemplate(), code);
            log.info("发送验证码：phone：{}， code:{}", mobile, code);
        } catch (Exception e) {
            log.error("发送验证码失败，电话为phoneNum=" + mobile);
            return Result.failed(ResultStatus.FAIL);
        }
        // 发送短信验证码
        return Result.success();
    }

    public String smsCacheKeyFactory(Integer actionType) {
        if (SmsActionEnum.isLogin(actionType)) {
            return SmsCacheConstants.PHONE_LOGIN_KEY;
        } else if (SmsActionEnum.isCancel(actionType)) {
            return SmsCacheConstants.PHONE_CANCEL_KEY;
        } else if (SmsActionEnum.isPhoneBindChange(actionType)){
            return SmsCacheConstants.PHONE_BIND_KEY;
        } else if (SmsActionEnum.isRegisterTccc(actionType)){
            return SmsCacheConstants.PHONE_REGISTER_TCCC_KEY;
        }else {
            throw new UnsupportedOperationException("不存在该请求方式获取验证码");
        }
    }
}
