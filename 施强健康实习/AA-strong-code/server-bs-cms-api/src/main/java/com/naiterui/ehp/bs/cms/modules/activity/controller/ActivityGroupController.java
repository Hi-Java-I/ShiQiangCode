package com.naiterui.ehp.bs.cms.modules.activity.controller;

import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityGroupCaseUpdateDTO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityGroupEffectiveUpdateDTO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityGroupListDTO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityGroupRemoveDTO;
import com.naiterui.ehp.bs.cms.modules.activity.service.IActivityGroupPatientDetailService;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityGroupInfoVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityGroupPatientDetailVO;
import com.naiterui.ehp.bs.cms.modules.oms.feign.support.PageResult;
import com.drstrong.health.common.vo.prescription.ActivityDiseaseVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;


/**
 * @author xushaohua
 * @since 2023/4/14
 */
@Api(value = "临观组相关接口", tags = "临观组相关接口")
@RestController
@RequestMapping("/activity/group")
public class ActivityGroupController {

    @Autowired
    private IActivityGroupPatientDetailService activityGroupPatientDetailService;

    @ApiOperation("cms-临观组搜索列表")
    @PostMapping("/list")
    public ResponseEntity<PageResult<ActivityGroupInfoVO>> listActivityGroup(@RequestBody @Valid ActivityGroupListDTO request) {
        return ResponseEntity.ok(activityGroupPatientDetailService.listActivityGroup(request));
    }

    @ApiOperation("cms-临观组搜索列表导出")
    @PostMapping("/export")
    public ResponseEntity<Void> exportActivityGroup(@RequestBody @Valid ActivityGroupListDTO request, HttpServletResponse response) {
        activityGroupPatientDetailService.exportActivityGroup(request, response);
        return ResponseEntity.ok();
    }

    @ApiOperation("cms-临观组患者临观信息详情")
    @GetMapping("/detail")
    public ResponseEntity<ActivityGroupPatientDetailVO> detail(@RequestParam("activityGroupPatientDetailId") Long activityGroupPatientDetailId) {
        return ResponseEntity.ok(activityGroupPatientDetailService.detail(activityGroupPatientDetailId));
    }

    @ApiOperation("cms-临观入组符合状态修改")
    @PostMapping("/status/effective/update")
    public ResponseEntity<Void> statusEffectiveUpdate(@RequestBody @Valid ActivityGroupEffectiveUpdateDTO activityGroupEffectiveUpdateDTO) {
        activityGroupPatientDetailService.statusEffectiveUpdate(activityGroupEffectiveUpdateDTO);
        return ResponseEntity.ok();
    }

    @ApiOperation("cms-临观病例状态修改")
    @PostMapping("/status/case/update")
    public ResponseEntity<Void> statusCaseUpdate(@RequestBody @Valid ActivityGroupCaseUpdateDTO activityGroupCaseUpdateDTO) {
        activityGroupPatientDetailService.statusCaseUpdate(activityGroupCaseUpdateDTO);
        return ResponseEntity.ok();
    }

    @ApiOperation("cms-将患者移出临观组")
    @PostMapping("/status/group/remove")
    public ResponseEntity<Void> statusGroupRemove(@RequestBody @Valid ActivityGroupRemoveDTO activityGroupRemoveDTO) {
        activityGroupPatientDetailService.statusGroupRemove(activityGroupRemoveDTO);
        return ResponseEntity.ok();
    }

    @GetMapping("/activityDisease/pageList")
    public ResponseEntity<com.drstrong.health.common.model.PageResult<ActivityDiseaseVO>> getActivityDiseasePage(@RequestParam(value = "patientUcId", required = true) Long patientUcId,
                                                                                                                @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
                                                                                                                @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        return ResponseEntity.ok(activityGroupPatientDetailService.getActivityDiseasePage(patientUcId, pageNo, pageSize));
    }

}
