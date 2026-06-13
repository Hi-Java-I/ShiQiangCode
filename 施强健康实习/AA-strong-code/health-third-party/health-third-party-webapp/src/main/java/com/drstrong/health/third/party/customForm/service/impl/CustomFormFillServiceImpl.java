package com.drstrong.health.third.party.customForm.service.impl;

import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.request.formFill.FormFillUpdateRequest;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.drstrong.health.third.party.customForm.plus.CustomFormFillRemoteApiPlus;
import com.drstrong.health.third.party.customForm.service.ICustomFormFillService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 表单填写记录 service impl
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:26 2025/3/11
 * @description ：表单填写记录 service impl
 */
@Service
public class CustomFormFillServiceImpl implements ICustomFormFillService {

    @Resource
    private CustomFormFillRemoteApiPlus customFormFillRemoteApiPlus;

    @Override
    public FormFillDetailResponse getFormFillById(Long id) {
        return customFormFillRemoteApiPlus.getFormFillById(id);
    }

    @Override
    public FormFillResponse saveFormFill(FormFillAddRequest addRequest) {
        return customFormFillRemoteApiPlus.saveFormFill(addRequest);
    }

    @Override
    public FormFillResponse updateFormFill(FormFillUpdateRequest updateRequest) {
        return customFormFillRemoteApiPlus.updateFormFill(updateRequest);
    }

    @Override
    public List<FormFillResponse> queryFormFillList(List<Long> fillIds, Long userId) {
        return customFormFillRemoteApiPlus.queryFormFillList(fillIds, userId);
    }
}
