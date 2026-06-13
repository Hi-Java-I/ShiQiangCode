package com.drstrong.health.cure.controller.api;

import cn.strong.common.base.Result;
import com.drstrong.health.common.dto.cure.HospitalBranchInfoDTO;
import com.drstrong.health.common.response.cure.HospitalBranchInfoResponse;
import com.drstrong.health.cure.service.HospitalBranchInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/21 15:02
 */
@Slf4j
@RestController
@RequestMapping("/cure/inner/hospital/branch")
public class HospitalBranchInfoApi {
    @Resource
    private HospitalBranchInfoService hospitalBranchInfoService;

    @PostMapping("/list")
    public Result<List<HospitalBranchInfoResponse>> list(@RequestBody HospitalBranchInfoDTO dto) {
        return Result.ok(hospitalBranchInfoService.list(dto));
    }

}