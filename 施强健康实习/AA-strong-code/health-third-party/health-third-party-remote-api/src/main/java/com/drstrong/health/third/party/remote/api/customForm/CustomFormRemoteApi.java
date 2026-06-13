package com.drstrong.health.third.party.remote.api.customForm;

import cn.strong.form.model.request.form.FormListRequest;
import cn.strong.form.model.response.form.FormDetailResponse;
import cn.strong.form.model.response.form.FormResponse;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 动态表单远程接口api
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:41 2025/3/11
 * @description ：动态表单远程接口api
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/custom-form")
public interface CustomFormRemoteApi {

    /**
     * 根据id查询表单信息
     * @param id
     * @return
     */
    @GetMapping(value = "/get-by-id")
    Result<FormDetailResponse> getFormById(@RequestParam("id") Long id);

    /**
     * 根据id查询表单信息
     * @param listRequest
     * @return
     */
    @PostMapping(value = "/list")
    Result<List<FormResponse>> getFormList(@RequestBody FormListRequest listRequest);
}
