package com.drstrong.health.third.party.followCustomForm.service;

import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.request.formFill.FormFillUpdateRequest;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;

import java.util.List;

/**
 * 随访动态表单
 * @author wuheng
 */
public interface IFollowCustomFormFillService {

    List<FormFillResponse> queryFormFillList(List<Long> fillIds, Long userId);
}
