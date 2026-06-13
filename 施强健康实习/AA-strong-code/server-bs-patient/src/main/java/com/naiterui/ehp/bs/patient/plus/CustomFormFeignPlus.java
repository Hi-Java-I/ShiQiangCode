package com.naiterui.ehp.bs.patient.plus;

import cn.strong.form.model.response.form.FormDetailResponse;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.remote.api.customForm.CustomFormRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 动态表单 feign plus
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:21 2025/3/16
 * @description ：动态表单 feign plus
 */
@Component
@Slf4j
public class CustomFormFeignPlus {

    @Resource
    private CustomFormRemoteApi customFormRemoteApi;

    public FormDetailResponse getFormById(Long id) {
        try {
            Result<FormDetailResponse> result = customFormRemoteApi.getFormById(id);
            if (!result.isSuccess()) {
                log.error("获取动态表单失败 id:{} result:{}", id, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("获取动态表单成功 id:{} result:{}", id, result);
            return result.getData();
        }catch (Exception e) {
            log.error("获取动态表单失败, id:{}, error:{}", id, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
