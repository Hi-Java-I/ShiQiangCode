package com.drstrong.health.third.party.customForm.plus;

import cn.strong.common.base.Result;
import cn.strong.form.api.FormRemoteApi;
import cn.strong.form.model.request.form.FormListRequest;
import cn.strong.form.model.response.form.FormDetailResponse;
import cn.strong.form.model.response.form.FormResponse;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 表单远程接口装饰
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:23 2025/3/11
 * @description ：表单远程接口装饰
 */
@Component
@Slf4j
public class CustomFormRemoteApiPlus {

    @Resource
    private FormRemoteApi formRemoteApi;

    public FormDetailResponse getFormById(Long id) {
        try {
            Result<FormDetailResponse> result = formRemoteApi.getFormById(id, null);
            if (!result.getSuccess()) {
                log.error("根据id获取表单接口异常，id:{}，result:{}", id, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("根据id获取表单接口成功，id:{}", id);
            return result.getData();
        }catch (Exception e) {
            log.error("根据id获取表单接口异常，id:{}，error:{}", id, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<FormResponse> getFormList(FormListRequest listRequest) {
        try {
            Result<List<FormResponse>> result = formRemoteApi.getFormList(listRequest);
            if (!result.getSuccess()) {
                log.error("获取表单列表接口异常，listRequest:{}，result:{}", listRequest, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("获取表单列表接口成功，listRequest:{}", listRequest);
            return result.getData();
        }catch (Exception e) {
            log.error("获取表单列表接口异常，listRequest:{}，error:{}", listRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
