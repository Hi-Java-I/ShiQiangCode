package com.naiterui.ehp.bs.doctor.fegin.plus;

import cn.hutool.core.collection.CollUtil;
import cn.strong.form.model.request.form.FormListRequest;
import cn.strong.form.model.response.form.FormDetailResponse;
import cn.strong.form.model.response.form.FormResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.payment.constants.ResultStatus;
import com.drstrong.health.third.party.remote.api.customForm.CustomFormFillRemoteApi;
import com.drstrong.health.third.party.remote.api.customForm.CustomFormRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 动态表单feign 装饰
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:37 2025/3/12
 * @description ：动态表单feign 装饰
 */
@Component
@Slf4j
public class CustomFormFeignPlus {

    @Resource
    private CustomFormRemoteApi customFormRemoteApi;

    @Resource
    private CustomFormFillRemoteApi customFormFillRemoteApi;
    public List<FormResponse> getFromListByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        try {
            Result<List<FormResponse>> result = customFormRemoteApi.getFormList(new FormListRequest().setIds(ids));
            if (!result.isSuccess()) {
                log.error("远程调用动态表单服务失败,参数ids:{}, result:{}", ids, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("远程调用动态表单服务成功,参数ids:{}", ids);
            return result.getData();
        }catch (Exception e) {
            log.error("远程调用动态表单服务异常,参数ids:{}, error:{}", ids, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<FormFillResponse> queryFormFillList(List<Long> fillIds, Long userId) {
        if (CollUtil.isEmpty(fillIds)) {
            return Collections.emptyList();
        }
        try {
            Result<List<FormFillResponse>> result = customFormFillRemoteApi.queryFormFillList(fillIds, userId);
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

    public FormDetailResponse getFormById(Long id) {
        try {
            Result<FormDetailResponse> result = customFormRemoteApi.getFormById(id);
            if (!result.isSuccess()) {
                log.error("获取动态表单失败 id:{} result:{}", id, result);
                throw new BusinessException(com.drstrong.health.common.enums.ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("获取动态表单成功 id:{} result:{}", id, result);
            return result.getData();
        }catch (Exception e) {
            log.error("获取动态表单失败, id:{}, error:{}", id, e);
            throw new BusinessException(com.drstrong.health.common.enums.ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
