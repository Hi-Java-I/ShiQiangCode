package com.drstrong.health.third.party.remote.api.customForm;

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
 * 动态表单填写记录 remoteApi
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:54 2025/3/11
 * @description ：动态表单填写记录 remoteApi
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/custom-form-fill")
public interface CustomFormFillRemoteApi {

    /**
     * 根据id查询表单填写记录
     * @param id
     * @return
     */
    @GetMapping(value = "/get-by-id")
    Result<FormFillDetailResponse> getFormFillById(@RequestParam("id") Long id);

    /**
     * 新增表单填写记录
     * @param addRequest
     * @return
     */
    @PostMapping(value = "/save")
    Result<FormFillResponse> saveFormFill(@RequestBody FormFillAddRequest addRequest);

    /**
     * 修改表单填写记录
     * @param updateRequest
     * @return
     */
    @PostMapping(value = "/update")
    Result<FormFillResponse> updateFormFill(@RequestBody FormFillUpdateRequest updateRequest);
    /**
     * 查询表单填写记录
     * @param fillIds
     * @param userId
     * @return
     */
    @GetMapping(value = "/get/fillInfo")
    Result<List<FormFillResponse>> queryFormFillList(@RequestParam("fillIds") List<Long> fillIds, @RequestParam(value = "userId", required = false) Long userId);
}
