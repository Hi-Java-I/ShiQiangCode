package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.dto.MedicalGroupDTO;
import com.drstrong.health.user.service.source.ISourceService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
/**
 * 医疗集团配置信息获取
 *
 * @author zhaotianhao
 * @date 2025/9/16 09:46
 */
@RestController
@RequestMapping("/inner/medical/group")
@Slf4j
public class InnerMedicalGroupController {

    @Resource
    private ISourceService sourceService;

    @ApiOperation("获取医疗集团信息")
    @GetMapping("/info")
    public Result<MedicalGroupDTO> getGroupInfo(@RequestParam("groupCode") Long groupCode) {
        return Result.success(sourceService.getGroupInfo(groupCode));
    }

}
