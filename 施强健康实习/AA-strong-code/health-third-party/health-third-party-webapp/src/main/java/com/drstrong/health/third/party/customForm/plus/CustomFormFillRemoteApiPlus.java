package com.drstrong.health.third.party.customForm.plus;

import cn.strong.common.base.Result;
import cn.strong.common.exception.BusinessRequestException;
import cn.strong.form.api.FormFillRemoteApi;
import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.request.formFill.FormFillUpdateRequest;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 表单填写远程接口plus
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:24 2025/3/11
 * @description ：表单填写远程接口plus
 */
@Component
@Slf4j
public class CustomFormFillRemoteApiPlus {

    @Resource
    private FormFillRemoteApi formFillRemoteApi;

    public FormFillDetailResponse getFormFillById(Long id) {
        try {
            Result<FormFillDetailResponse> result = formFillRemoteApi.getFormFillDetail(id, null);
            if (!result.getSuccess()) {
                log.error("根据id获取表单填写接口异常，id:{}，result:{}", id, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("根据id获取表单填写接口成功，id:{}", id);
            return result.getData();
        }catch (Exception e) {
            log.error("根据id获取表单填写接口异常，id:{},error:{}", id, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public FormFillResponse saveFormFill(FormFillAddRequest addRequest) {
        try {
            Result<FormFillResponse> result = formFillRemoteApi.saveFormFill(addRequest);
            if (!result.getSuccess()) {
                log.error("保存表单填写接口异常，addRequest:{}，result:{}", addRequest, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("保存表单填写接口成功，addRequest:{}", addRequest);
            return result.getData();
        }catch (Exception e) {
            log.error("保存表单填写接口异常，addRequest:{},error:{}", addRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public FormFillResponse updateFormFill(FormFillUpdateRequest updateRequest) {
        try {
            Result<FormFillResponse> result = formFillRemoteApi.updateFormFill(updateRequest);
            if (!result.getSuccess()) {
                log.error("更新表单填写接口异常，updateRequest:{}，result:{}", updateRequest, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("更新表单填写接口成功，updateRequest:{}", updateRequest);
            return result.getData();
        }catch (Exception e) {
            log.error("更新表单填写接口异常，updateRequest:{},error:{}", updateRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 获取动态表单填充内容列表
     * @param fillIds  填充内容id
     * @param userId    用户id
     * @return
     */
    public List<FormFillResponse> queryFormFillList(List<Long> fillIds, Long userId) {
        try {
            Result<List<FormFillResponse>> result = formFillRemoteApi.queryFormFillList(fillIds, userId);
            if (!result.getSuccess()) {
                log.error("获取动态表单填充内容列表查询失败，fillIds:{},userId:{}", fillIds, userId);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("获取动态表单填充内容列表查询成功，fillIds:{},userId:{}", fillIds, userId);
            return result.getData();
        }catch (Exception e) {
            log.error("获取动态表单填充内容列表查询异常，fillIds:{},userId:{},error:{}", fillIds, userId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
