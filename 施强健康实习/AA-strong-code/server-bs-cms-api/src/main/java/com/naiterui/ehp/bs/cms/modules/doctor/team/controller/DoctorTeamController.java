package com.naiterui.ehp.bs.cms.modules.doctor.team.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DoctorTeamRequest;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.naiterui.ehp.bs.cms.modules.survey.fegin.DoctorFeignClientNew;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/doctor/team")
@Api(tags = "【CMS端】医生团队")
public class DoctorTeamController {

    @Autowired
    private DoctorFeignClientNew doctorFeignClient;

    @ApiOperation("医生团队列表搜索")
    @PostMapping("/listDoctorTeam")
    public Result<PageResult<DoctorTeamDetailResponse>> listDoctorTeam(@RequestBody @Valid DoctorTeamRequest request) {
        log.info("医生团队列表搜索，请求参数：{}", request);
        Result<PageResult<DoctorTeamDetailResponse>> result = doctorFeignClient.listDoctorTeam(request);
        log.info("医生团队列表搜索，返回结果：{}", result);
        return result;
    }

}
