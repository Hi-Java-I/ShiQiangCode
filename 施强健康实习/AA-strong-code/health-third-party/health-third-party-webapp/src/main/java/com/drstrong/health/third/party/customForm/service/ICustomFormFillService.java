package com.drstrong.health.third.party.customForm.service;

import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.request.formFill.FormFillUpdateRequest;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;

import java.util.List;

/**
 * 表单填写service
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:22 2025/3/11
 * @description ：表单填写service
 */
public interface ICustomFormFillService {
    FormFillDetailResponse getFormFillById(Long id);

    FormFillResponse saveFormFill(FormFillAddRequest addRequest);

    FormFillResponse updateFormFill(FormFillUpdateRequest updateRequest);

    List<FormFillResponse> queryFormFillList(List<Long> fillIds, Long userId);
}
