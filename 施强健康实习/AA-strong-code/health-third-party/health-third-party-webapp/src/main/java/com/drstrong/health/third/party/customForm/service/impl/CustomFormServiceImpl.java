package com.drstrong.health.third.party.customForm.service.impl;

import cn.strong.form.model.request.form.FormListRequest;
import cn.strong.form.model.response.form.FormDetailResponse;
import cn.strong.form.model.response.form.FormResponse;
import com.drstrong.health.third.party.customForm.plus.CustomFormRemoteApiPlus;
import com.drstrong.health.third.party.customForm.service.ICustomFormService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 动态表单 service impl
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:27 2025/3/11
 * @description ：动态表单 service impl
 */
@Service
public class CustomFormServiceImpl implements ICustomFormService {

    @Resource
    private CustomFormRemoteApiPlus customFormRemoteApiPlus;

    @Override
    public FormDetailResponse getFormById(Long id) {
        return customFormRemoteApiPlus.getFormById(id);
    }

    @Override
    public List<FormResponse> getFormList(FormListRequest listRequest) {
        return customFormRemoteApiPlus.getFormList(listRequest);
    }
}
