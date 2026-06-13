package com.drstrong.health.third.party.customForm.controller;

import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.request.formFill.FormFillUpdateRequest;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.customForm.service.ICustomFormFillService;
import com.drstrong.health.third.party.remote.api.customForm.CustomFormFillRemoteApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 表单填写controller
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:04 2025/3/11
 * @description ：表单填写controller
 */
@RestController
@RequestMapping(value = "/custom-form-fill")
public class CustomFormFillController implements CustomFormFillRemoteApi {

    @Resource
    private ICustomFormFillService customFormFillService;

    @Override
    public Result<FormFillDetailResponse> getFormFillById(Long id) {
        return Result.success(customFormFillService.getFormFillById(id));
    }

    @Override
    public Result<FormFillResponse> saveFormFill(FormFillAddRequest addRequest) {
        return Result.success(customFormFillService.saveFormFill(addRequest));
    }

    @Override
    public Result<FormFillResponse> updateFormFill(FormFillUpdateRequest updateRequest) {
        return Result.success(customFormFillService.updateFormFill(updateRequest));
    }

    @Override
    public Result<List<FormFillResponse>> queryFormFillList(List<Long> fillIds, Long userId) {
        return Result.success(customFormFillService.queryFormFillList(fillIds, userId));
    }
}
