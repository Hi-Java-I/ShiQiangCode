package com.drstrong.health.third.party.remote.api.followCustomForm;

import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.request.formFill.FormFillUpdateRequest;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


/**
 * 随访动态表单
 * @author wuheng
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/custom-form-fill")
public interface FollowCustomFormFillRemoteApi {

    /**
     * 查询表单填写记录
     * @param fillIds
     * @param userId
     * @return
     */
    @GetMapping(value = "/get/fillInfo")
    Result<List<FormFillResponse>> queryFormFillList(@RequestParam("fillIds") List<Long> fillIds, @RequestParam(value = "userId", required = false) Long userId);
}
