package com.drstrong.health.third.party.followCustomForm.controller;

import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.request.formFill.FormFillUpdateRequest;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.customForm.service.ICustomFormFillService;
import com.drstrong.health.third.party.followCustomForm.service.IFollowCustomFormFillService;
import com.drstrong.health.third.party.remote.api.customForm.CustomFormFillRemoteApi;
import com.drstrong.health.third.party.remote.api.followCustomForm.FollowCustomFormFillRemoteApi;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;


@RestController
@RequestMapping(value = "/inner/custom-form-fill")
public class FollowCustomFormFillController implements FollowCustomFormFillRemoteApi {

    @Resource
    private IFollowCustomFormFillService followCustomFormFillService;

    @Override
    @GetMapping({"/get/fillInfo"})
    public Result<List<FormFillResponse>> queryFormFillList(@RequestParam("fillIds") List<Long> fillIds, @RequestParam(value = "userId",required = false) Long userId) {
        return Result.success(followCustomFormFillService.queryFormFillList(fillIds, userId));
    }
}
