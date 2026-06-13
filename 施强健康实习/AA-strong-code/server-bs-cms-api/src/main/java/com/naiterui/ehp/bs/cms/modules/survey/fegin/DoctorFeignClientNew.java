package com.naiterui.ehp.bs.cms.modules.survey.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DoctorTeamRequest;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.validation.Valid;

@RequestMapping("inner")
@FeignClient(name = ServiceNameConstants.DOCTOR)
public interface DoctorFeignClientNew {

    /**
     * 医生团队列表搜索
     */
    @PostMapping("/team/listDoctorTeam")
    Result<PageResult<DoctorTeamDetailResponse>> listDoctorTeam(@RequestBody @Valid DoctorTeamRequest request);
}
