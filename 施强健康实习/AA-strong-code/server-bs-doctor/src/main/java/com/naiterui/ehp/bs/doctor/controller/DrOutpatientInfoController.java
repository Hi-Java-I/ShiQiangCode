package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.domain.DrOutpatientInfo;
import com.naiterui.ehp.bs.doctor.dto.*;
import com.naiterui.ehp.bs.doctor.service.DrOutpatientInfoService;
import com.naiterui.ehp.bs.doctor.vo.DrOutpatientInfoOperationRecordVO;
import com.drstrong.health.common.vo.DrOutpatientInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("drOutpatientInfo")
@Api(value = "医生坐诊机构", tags = "医生坐诊机构")
@Slf4j
public class DrOutpatientInfoController {

    @Autowired
    private DrOutpatientInfoService drOutpatientInfoService;

    @ApiOperation(value = "添加医生坐诊机构")
    @PostMapping("/add")
    public Result<DrOutpatientInfoVO> drOutpatientInfoAdd(@RequestBody @Valid DrOutpatientInfoAddDTO request) {
        log.info("医生坐诊机构 drOutpatientInfo/add  request={}", request);
        request.setUcUserId(UserUtil.getUserId()).setUcRole(UserUtil.getRole());
        return Result.success(drOutpatientInfoService.drOutpatientInfoAdd(request));
    }

    @ApiOperation(value = "删除医生坐诊机构")
    @PostMapping("/remove")
    public Result<Void> drOutpatientInfoRemove(@RequestBody DrOutpatientInfoCommonDTO request) {
        log.info("医生坐诊机构 drOutpatientInfo/remove  request={}", request);
        request.setUcUserId(UserUtil.getUserId()).setUcRole(UserUtil.getRole());
        drOutpatientInfoService.drOutpatientInfoRemove(request);
        return Result.success();
    }

    @ApiOperation(value = "编辑医生坐诊机构")
    @PostMapping("/update")
    public Result<Void> drOutpatientInfoUpdate(@RequestBody @Valid DrOutpatientInfoUpdateDTO dto) {
        log.info("医生坐诊机构 drOutpatientInfo/update  request={}", dto);
        List<DrOutpatientInfoDTO> request = dto.getDrOutpatientInfos();
        request.forEach(x -> x.setUcUserId(UserUtil.getUserId()).setUcRole(UserUtil.getRole()));
        drOutpatientInfoService.drOutpatientInfoUpdate(request);
        return Result.success();
    }

    /**
     * 兼容数据库里面存第一执业医院和不存第一执业医院
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "医生坐诊机构列表")
    @PostMapping("/list")
    public Result<List<DrOutpatientInfoVO>> drOutpatientInfoList(@RequestBody @Valid DrOutpatientInfoCommonDTO request) {
        log.info("医生坐诊机构 drOutpatientInfo/list  request={}", request);
        request.setUcUserId(UserUtil.getUserId()).setUcRole(UserUtil.getRole());
        List<DrOutpatientInfoVO> vos = drOutpatientInfoService.drOutpatientInfoList(request);
        return Result.success(vos);
    }

    @ApiOperation(value = "医生坐诊机构详情")
    @PostMapping("/detail")
    public Result<DrOutpatientInfoVO> drOutpatientInfoDetail(@RequestBody @Valid DrOutpatientInfoCommonDTO request) {
        log.info("医生坐诊机构 drOutpatientInfo/detail  request={}", request);
        request.setUcUserId(UserUtil.getUserId()).setUcRole(UserUtil.getRole());
        DrOutpatientInfoVO vo = drOutpatientInfoService.drOutpatientInfoDetail(request);
        return Result.success(vo);
    }

    @ApiOperation(value = "门诊排班操作记录-查询最新一条")
    @PostMapping("/operationRecord/latest")
    public Result<DrOutpatientInfoOperationRecordVO> drOutpatientInfoLatestOperationRecord(@RequestBody @Valid DrOutpatientInfoOperationRecordDTO request) {
        log.info("医生坐诊机构 drOutpatientInfo/operationRecord/latest  request={}", request);
        DrOutpatientInfoOperationRecordVO vo = drOutpatientInfoService.drOutpatientInfoLatestOperationRecord(request);
        return Result.success(vo);
    }

}
