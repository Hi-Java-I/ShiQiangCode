package com.naiterui.ehp.bs.cms.modules.evaluation.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.evaluation.remote.api.EvaluationServiceApi;
import com.drstrong.health.evaluation.remote.domain.dto.PennantRewardRecordSearchDTO;
import com.drstrong.health.evaluation.remote.domain.dto.PennantRewardRecordShieldingDTO;
import com.drstrong.health.evaluation.remote.domain.vo.PennantRewardRecordDetailVO;
import com.drstrong.health.evaluation.remote.domain.vo.PennantRewardRecordListVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.evaluation.dto.UpdateEvaluationSwitchDTO;
import com.naiterui.ehp.bs.cms.modules.evaluation.feign.EvaluationSwitchVO;
import com.naiterui.ehp.bs.cms.modules.evaluation.feign.IDoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.evaluation.service.IPennantRewardRecordService;
import com.naiterui.ehp.bs.cms.modules.evaluation.vo.EvaluationSwitchDetail;
import com.naiterui.ehp.bs.cms.modules.oms.service.IEvaluationService;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;

@Slf4j
@Validated
@Api(tags = "评价相关")
@RestController
@RequestMapping(value = "/evaluation/cms")
public class EvaluationController {

    @Autowired
    IDoctorFeignClient doctorFeignClient;

    @Autowired
    EvaluationServiceApi evaluationServiceApi;

    @Autowired
    private IPennantRewardRecordService pennantRewardRecordService;

    @Autowired
    private IEvaluationService evaluationService;

    @SysLog("获取锦旗和评价模块开关")
    @GetMapping(value = "/switch/evaluation/detail")
    @ApiOperation("获取锦旗和评价模块开关")
    @PreAuthorize("hasPermission(authenticated,'evaluation:switch:detail')")
    public CommonResponse<EvaluationSwitchDetail> evaluationSwitchDetail(@RequestParam("ucDoctorId") Long ucDoctorId) {
        EvaluationSwitchVO vo = doctorFeignClient.getEvaluationAndPennantSwitchStatus(ucDoctorId);
        log.info("/evaluation/cms/switch/evaluation/detail evaluationSwitchDetail ucDoctorId={},response={}", ucDoctorId, vo);
        EvaluationSwitchDetail detail = new EvaluationSwitchDetail();
        detail.setEvaluationFlag(vo.getEvaluation());
        detail.setPennantFlag(vo.getPennant());
        return CommonResponse.success(detail);
    }

    @SysLog("修改医生锦旗或评价模块开关状态")
    @PostMapping(value = "/switch/evaluation/update")
    @ApiOperation("锦旗和评价模块开关")
    @PreAuthorize("hasPermission(authenticated,'evaluation:switch:update')")
    public CommonResponse<Boolean> updateEvaluationSwitch(@RequestBody @Valid UpdateEvaluationSwitchDTO dto) {
        log.info("/evaluation/cms/switch/evaluation/update updateEvaluationSwitch  params={}", dto);
        Boolean response = doctorFeignClient.updateEvaluationSwitch(dto.getUcDoctorId(), dto.getSwitchType(), dto.getSwitchStatus());
        return CommonResponse.success(response);
    }

    @SysLog("屏蔽和取消屏蔽赠送锦旗记录")
    @PostMapping(value = "/pennantRewardRecord/shielding/update")
    @ApiOperation("屏蔽和取消屏蔽赠送锦旗记录")
    @PreAuthorize("hasPermission(authenticated,'evaluation:pennant:update')")
    public CommonResponse<Boolean> updatePennantRewardRecordShielding(@RequestBody @Valid PennantRewardRecordShieldingDTO dto) {
        JwtUser user = UserUtils.getUser();
        dto.setOperatedById(user.getId() == null ? "" : user.getId().toString());
        dto.setOperatedBy(user.getUsername());
        log.info("/evaluation/cms/pennantRewardRecord/shielding/update updatePennantRewardRecordShielding  params={}, user={}", dto, user);
        return evaluationServiceApi.updatePennantRewardRecordShielding(dto);
    }

    @SysLog("CMS锦旗详情")
    @GetMapping(value = "/pennantRewardRecord/detail")
    @ApiOperation("CMS锦旗详情")
    @PreAuthorize("hasPermission(authenticated,'evaluation:pennant:detail')")
    public CommonResponse<PennantRewardRecordDetailVO> pennantRewardRecordDetail(@RequestParam("pennantRewardRecordId")Long pennantRewardRecordId) {
        log.info("/evaluation/cms/pennantRewardRecord/detail pennantRewardRecordDetail pennantRewardRecordId={}", pennantRewardRecordId);
        return evaluationService.pennantRewardRecordDetail(pennantRewardRecordId);
    }

    @SysLog("CMS锦旗列表搜索")
    @PostMapping(value = "/pennantRewardRecord/list")
    @ApiOperation("CMS锦旗列表搜索")
    @PreAuthorize("hasPermission(authenticated,'evaluation:pennant:detail')")
    public CommonResponse<PageResult<PennantRewardRecordListVO>> pennantRewardRecordList(@RequestBody @Valid PennantRewardRecordSearchDTO dto) {
        log.info("/evaluation/cms/pennantRewardRecord/list pennantRewardRecordList params={}", dto);
        return evaluationServiceApi.pennantRewardRecordList(dto);
    }

    @SysLog("CMS导出锦旗记录列表")
    @PostMapping(value = "/pennantRewardRecord/export")
    @ApiOperation("CMS导出锦旗记录列表")
    @PreAuthorize("hasPermission(authenticated,'evaluation:pennant:export')")
    public void exportPennantRewardRecordList(@RequestBody PennantRewardRecordSearchDTO dto, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        log.info("/evaluation/cms/pennantRewardRecord/export exportPennantRewardRecordList params={}", dto);
        pennantRewardRecordService.exportPennantRewardRecordList(dto, request, response);
    }
}
