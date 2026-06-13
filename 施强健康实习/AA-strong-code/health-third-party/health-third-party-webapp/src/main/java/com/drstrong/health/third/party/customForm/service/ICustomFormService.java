package com.drstrong.health.third.party.customForm.service;

import cn.strong.form.model.request.form.FormListRequest;
import cn.strong.form.model.response.form.FormDetailResponse;
import cn.strong.form.model.response.form.FormResponse;

import java.util.List;

/**
 * 动态表单service
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:21 2025/3/11
 * @description ：动态表单service
 */
public interface ICustomFormService {
    FormDetailResponse getFormById(Long id);

    List<FormResponse> getFormList(FormListRequest listRequest);

}
