package com.naiterui.ehp.bs.emr.controller.inner;

import com.drstrong.health.common.model.Result;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.emr.service.InnerBackService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@Validated
@RestController
@RequestMapping("/inner/back")
public class InnerBackController {

    @Resource
    private InnerBackService innerBackService;

    @PostMapping("/fix-patient-disease")
    @ApiOperation(value = "诊断数据清洗", httpMethod = "POST")
    public Result<Integer> offlineUploadChecklistFile(@RequestParam(value = "starTime", required = false)
                                                      @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
                                                      @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime starTime,
                                                      @RequestParam(value = "endTime", required = false)
                                                      @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
                                                      @RequestParam(value = "ids",required = false) List<String> ids,
                                                      @RequestParam(value = "isUpdate")Integer isUpdate) {
        log.info("invoke fixPatientDisease starTime:{} endTime:{}",starTime,endTime);
        Integer resultCount = innerBackService.fixPatientDisease(starTime,endTime,ids,isUpdate);
        log.info("invoke fixPatientDisease success:{}",resultCount);
        return Result.success(resultCount);
    }
}
