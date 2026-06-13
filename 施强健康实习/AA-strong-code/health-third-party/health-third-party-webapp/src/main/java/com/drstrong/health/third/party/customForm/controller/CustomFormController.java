package com.drstrong.health.third.party.customForm.controller;

import cn.strong.form.model.request.form.FormListRequest;
import cn.strong.form.model.response.form.FormDetailResponse;
import cn.strong.form.model.response.form.FormResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.customForm.service.ICustomFormService;
import com.drstrong.health.third.party.remote.api.customForm.CustomFormRemoteApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 动态表单controller
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:04 2025/3/11
 * @description ：动态表单controller
 */
@RestController
@RequestMapping(value = "/custom-form")
public class CustomFormController implements CustomFormRemoteApi {

    @Resource
    private ICustomFormService customFormService;

    @Override
    public Result<FormDetailResponse> getFormById(Long id) {
        return Result.success(customFormService.getFormById(id));
    }

    @Override
    public Result<List<FormResponse>> getFormList(FormListRequest listRequest) {
        return Result.success(customFormService.getFormList(listRequest));
    }
}
