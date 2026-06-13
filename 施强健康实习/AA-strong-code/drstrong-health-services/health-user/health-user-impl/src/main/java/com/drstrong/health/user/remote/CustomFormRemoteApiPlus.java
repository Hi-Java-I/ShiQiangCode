package com.drstrong.health.user.remote;

import cn.strong.form.model.request.form.FormListRequest;
import cn.strong.form.model.response.form.FormDetailResponse;
import cn.strong.form.model.response.form.FormResponse;
import cn.hutool.json.JSONUtil;
import cn.strong.form.model.request.formFill.FormFillUpdateRequest;
import cn.strong.form.model.response.form.FormDetailResponse;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.remote.api.customForm.CustomFormFillRemoteApi;
import com.drstrong.health.third.party.remote.api.customForm.CustomFormRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Component
public class CustomFormRemoteApiPlus {

    @Resource
    private CustomFormFillRemoteApi customFormFillRemoteApi;

    @Resource
    private CustomFormRemoteApi customFormRemoteApi;

    public FormFillDetailResponse queryFaceData(Long id) {
        try {
            Result<FormFillDetailResponse> result = customFormFillRemoteApi.getFormFillById(id);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[third_party服务调用异常:customFormFillRemoteApi-getFormFillById] id :{},result:{}", id, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[third_party服务调用异常:customFormFillRemoteApi-getFormFillById]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public FormFillDetailResponse getFormFillById(Long id) {
        try {
            log.info("远程调用third_party服务获取量表填写结果,id:{}", id);
            Result<FormFillDetailResponse> result = customFormFillRemoteApi.getFormFillById(id);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[third_party服务调用异常:customFormFillRemoteApi-getFormFillById] id :{},result:{}", id, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[third_party服务调用异常:customFormFillRemoteApi-getFormFillById]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public FormDetailResponse getFormById(Long id) {
        try {
            log.info("远程调用third_party服务获取量表信息,id:{}", id);
            Result<FormDetailResponse> result = customFormRemoteApi.getFormById(id);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[third_party服务调用异常:customFormRemoteApi-getFormById] id :{},result:{}", id, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[third_party服务调用异常:customFormRemoteApi-getFormById]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public FormFillResponse updateFormFill(FormFillUpdateRequest request) {
        try {
            log.info("远程调用third_party服务修改量表结果,request:{}", JSONUtil.toJsonStr(request));
            Result<FormFillResponse> result = customFormFillRemoteApi.updateFormFill(request);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[third_party服务调用异常:customFormFillRemoteApi-updateFormFill] request :{},result:{}", JSONUtil.toJsonStr(request), result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[third_party服务调用异常:customFormFillRemoteApi-updateFormFill]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public List<FormResponse> getFormList(FormListRequest listRequest) {
        try {
            Result<List<FormResponse>> result = customFormRemoteApi.getFormList(listRequest);
            log.info("[third_party服务调用成功:getFormList-getFormList] request:{}", JSON.toJSONString(listRequest));
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[third_party服务调用异常:customFormFillRemoteApi-getFormList] id :{},result:{}", JSON.toJSONString(listRequest), result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[third_party服务调用异常:customFormFillRemoteApi-getFormList]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public FormDetailResponse getById(Long id) {
        try {
            Result<FormDetailResponse> result = customFormRemoteApi.getFormById(id);
            if (!result.isSuccess()) {
                log.error("[third_party服务调用异常:customFormRemoteApi-getFormById] id :{},result:{}", id, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("[third_party服务调用成功:customFormRemoteApi-getFormById] id :{}", id);
            return result.getData();
        }catch (Exception e) {
            log.error("[third_party服务调用异常:customFormRemoteApi-getFormById] id :{},error:{}", id, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
