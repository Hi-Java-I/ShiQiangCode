package com.naiterui.ehp.bs.doctor.remote.pro;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.payment.constants.ResultStatus;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.BuildThirdPartyUrlRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.response.BuildThirdPartyUrlResponse;
import com.drstrong.health.third.party.remote.api.customForm.CustomFormFillRemoteApi;
import com.drstrong.health.third.party.remote.api.digitalmarketing.healthtask.HealthTaskRemoteApi;
import com.drstrong.health.third.party.remote.api.quark.QuarkOcrRemoteApi;
import com.drstrong.health.third.party.remote.api.followCustomForm.FollowCustomFormFillRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Optional;
import java.util.Collections;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/4/7 19:45
 * @ClassName: ThirdPartyFeignPlus
 * @Description : 三方服务远程plus
 */
@Component
@Slf4j
public class ThirdPartyFeignPlus {

    @Resource
    private HealthTaskRemoteApi healthTaskRemoteApi;

    @Resource
    private QuarkOcrRemoteApi quarkOcrRemoteApi;

    @Resource
    private FollowCustomFormFillRemoteApi followCustomFormFillRemoteApi;

    public String ocr(MultipartFile file) {
        log.info("调用夸克ocr识别");
        try {
            Result<String> ocrCommonStr = quarkOcrRemoteApi.scOcrCommonStr(file);
            log.info("调用夸克ocr识别结果:{}", JSONObject.toJSONString(ocrCommonStr));
            return Optional.ofNullable(ocrCommonStr)
                    .map(Result::getMsg)
                    .orElse("");
        } catch (Exception e) {
            log.error("调用夸克ocr识别异常:", e);
            throw new RuntimeException(e);
        }
    }
    public BuildThirdPartyUrlResponse buildThirdPartyUrl(BuildThirdPartyUrlRequest request) {
        log.info("拼接三方免登录URL, request:{}", request);
        try {
            Result<BuildThirdPartyUrlResponse> result = healthTaskRemoteApi.buildThirdPartyUrl(request);
            log.info("拼接三方免登录URL, result:{}", result);
            if (ObjectUtil.isNull(result) || !result.isSuccess() || ObjectUtil.isNull(result.getData())) {
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("拼接三方免登录URL，e:", e);
            return null;
        }
    }

    /**
     * 获取动态表单结果
     * @param fillIds
     * @param userId 非必填
     * @return
     */
    public List<FormFillResponse> queryFormFillList(List<Long> fillIds, Long userId) {
        if (CollUtil.isEmpty(fillIds)) {
            return Collections.emptyList();
        }
        try {
            Result<List<FormFillResponse>> result = followCustomFormFillRemoteApi.queryFormFillList(fillIds, userId);
            if (!result.isSuccess()) {
                log.error("远程调用动态表单服务获取填充信息失败,参数ids:{}, result:{}", fillIds, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("远程调用动态表单服务获取填充信息成功,参数ids:{}", fillIds);
            return result.getData();
        }catch (Exception e) {
            log.error("远程调用动态表单服务获取填充信息异常,参数ids:{}, error:{}", fillIds, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
