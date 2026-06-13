package com.drstrong.health.third.party.followCustomForm.remote;

import cn.strong.common.base.Result;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.drstrong.health.common.response.hospital.followup.PatientFollowupPlanDetailInfoResponse;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupPlanCardRequest;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupPlanDetailCompleteRequest;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupStatusRequest;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupWorkOrderRequest;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;


/**
 * 随访动态表单
 * @author wuheng
 */
@FeignClient(name = "custom-form",path = "/inner", url = "${feign.url.hospital.custom.form:}", configuration = RouteFeignHeaderConfig.class)
public interface FollowCustomFormRemoteApi {

    @GetMapping("/form-fill/formfill/list")
    Result<List<FormFillResponse>> queryFormFillList(@RequestParam("id") List<Long> fillIds, @RequestParam(value = "userId",required = false) Long userId);
}
