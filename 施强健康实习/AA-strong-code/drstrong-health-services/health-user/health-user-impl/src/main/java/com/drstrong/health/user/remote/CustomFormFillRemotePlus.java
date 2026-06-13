package com.drstrong.health.user.remote;

import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.request.formFill.FormFillUpdateRequest;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.remote.api.customForm.CustomFormFillRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.List;

/**
 * 表单填写 feign plus
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:17 2025/3/14
 * @description ：表单填写 feign plus
 */
@Component
@Slf4j
public class CustomFormFillRemotePlus {

    @Resource
    private CustomFormFillRemoteApi customFormFillRemoteApi;

    public FormFillDetailResponse getFormFillById(Long id) {
        try {
            Result<FormFillDetailResponse> result = customFormFillRemoteApi.getFormFillById(id);
            if (!result.isSuccess()) {
                log.error("根据id查询表单填写服务调用异常, request:{}, result:{}", id, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("根据id查询表单填写服务调用成功, request:{}", id);
           return result.getData();
        }catch (Exception e) {
            log.error("根据id查询表单填写服务调用异常, request:{}, error:{}", id, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public FormFillResponse saveFormFill(FormFillAddRequest addRequest) {
        try {
            Result<FormFillResponse> result = customFormFillRemoteApi.saveFormFill(addRequest);
            if (!result.isSuccess()) {
                log.error("表单填写服务调用异常, request:{}, result:{}", addRequest, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("表单填写服务调用成功, request:{}", addRequest);
            return result.getData();
        }catch (Exception e) {
            log.error("表单填写服务调用异常, request:{}, error:{}", addRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public FormFillResponse updateFormFill(FormFillUpdateRequest updateRequest) {
        try {
            Result<FormFillResponse> result = customFormFillRemoteApi.updateFormFill(updateRequest);
            if (!result.isSuccess()) {
                log.error("表单填写修改服务调用异常, request:{}, result:{}", updateRequest, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("表单填写修改服务调用成功, request:{}", updateRequest);
            return result.getData();
        }catch (Exception e) {
            log.error("表单填写修改服务调用异常, request:{}, error:{}", updateRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<FormFillResponse> queryFormFillList(List<Long> fillIds, Long userId) {
        try {
            Result<List<FormFillResponse>> result = customFormFillRemoteApi.queryFormFillList(fillIds, userId);
            if (!result.isSuccess()) {
                log.error("列表查询表单填写服务调用异常, fillIds:{}, userId：{} ,result:{}", fillIds, userId, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            return result.getData();
        } catch (Exception e) {
            log.error("列表查询表单填写服务调用异常, fillIds:{}, userId：{} , error:{}", fillIds, userId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
