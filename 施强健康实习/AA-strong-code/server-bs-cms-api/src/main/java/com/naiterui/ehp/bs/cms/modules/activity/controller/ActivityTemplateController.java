package com.naiterui.ehp.bs.cms.modules.activity.controller;

import com.drstrong.health.common.enums.PrescriptionRecomStatusEnum;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityRelationMsgVO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityTemplateDTO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityTemplateNewDTO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityTemplateOffDTO;
import com.naiterui.ehp.bs.cms.modules.activity.request.ActivityTemplateRequest;
import com.naiterui.ehp.bs.cms.modules.activity.service.ActivityTemplateService;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityReleationInfoVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityTemplateNewVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityTemplateVO;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.PrescriptionRecomQueryVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.PrescriptionRecomVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


/**
 * 活动模板
 */
@Api(value = "活动模板", tags = {"活动模板操作接口"})
@RestController
@RequestMapping(value = "/activityTemplate")
public class ActivityTemplateController {

    @Resource
    private ActivityTemplateService activityTemplateService;

    @Resource
    private IPrescriptionRecomService prescriptionRecomService;

    @ApiOperation("新增/编辑活动")
    @PostMapping("/addOrUpdateNew")
    @PreAuthorize("hasPermission(authenticated,'activity:template:add')")
    public ResponseEntity<ActivityRelationMsgVO> addOrUpdateNew(@RequestBody @Valid ActivityTemplateNewDTO activityTemplateNewDTO) throws BusinessException {
        ActivityRelationMsgVO vo = activityTemplateService.addOrUpdateNew(activityTemplateNewDTO);
        return ResponseEntity.ok(vo);
    }

    @ApiOperation("活动下架")
    @PostMapping("/off")
    public ResponseEntity<Void> activityTemplateOff(@RequestBody @Valid ActivityTemplateOffDTO activityTemplateOffDTO) {
        activityTemplateService.activityTemplateOff(activityTemplateOffDTO);
        return ResponseEntity.ok();
    }

    @ApiOperation(value = "活动模板详情 临观新版")
    @GetMapping("/detailNew")
    @PreAuthorize("hasPermission(authenticated,'activity:template:detail')")
    public ResponseEntity<ActivityTemplateNewVO> activityTemplateDetailNew(@RequestParam("activityTemplateId") Long activityTemplateId) {
        return ResponseEntity.ok(activityTemplateService.getActivityTemplateDetailNew(activityTemplateId));
    }

    @ApiOperation("活动模板名称是否有效")
    @GetMapping("/nameIfValid")
    public ResponseEntity<Boolean> nameIfValid(String activityTemplateName, Integer activityType) {
        return ResponseEntity.ok(activityTemplateService.nameIfValid(activityTemplateName, activityType));
    }

    @ApiOperation("查看临观组列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "activityTemplateName", value = "模板名称", required = false, dataType = "String", paramType = "add"),
            @ApiImplicitParam(name = "activityType", value = "模板类型 1: 线上 2：线下", required = false, dataType = "number", paramType = "add"),
            @ApiImplicitParam(name = "status", value = "活动状态：0:未开始/1:进行中/2:已结束", required = false, dataType = "number", paramType = "add"),
            @ApiImplicitParam(name = "beginTime", value = "模板生效开始时间", required = false, dataType = "date", paramType = "add"),
            @ApiImplicitParam(name = "endTime", value = "模板生效结束时间", required = false, dataType = "date", paramType = "add"),
    })
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'activity:template:list')")
    public ResponseEntity<PageVO<ActivityTemplateVO>> list(ActivityTemplateRequest request) {
        PageVO<ActivityTemplateVO> pageVO = activityTemplateService.queryActivityTemplatePage(request);
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("搜索推荐处方+活动套餐")
    @GetMapping("activityReleationInfo")
    public ResponseEntity<List<ActivityReleationInfoVO>> getActivityReleationInfo(@RequestParam("key") String key, @RequestParam("agencyId") Integer agencyId) {
        return ResponseEntity.ok(prescriptionRecomService.getActivityReleationInfo(key, agencyId));
    }

    @ApiOperation("查询推荐处方审核枚举")
    @GetMapping("prescription/getPrescriptionRecomStatusEnum")
    public Result<PrescriptionRecomStatusEnum[]> getPrescriptionRecomStatusEnum() {
        return Result.success(PrescriptionRecomStatusEnum.values());
    }

    //===================================以下废弃================================================

    @ApiOperation(value = "活动模板详情")
    @GetMapping("/detail")
    @PreAuthorize("hasPermission(authenticated,'activity:template:detail')")
    public ResponseEntity<ActivityTemplateVO> activityTemplateDetail(Long id) {
        return ResponseEntity.ok(activityTemplateService.getActivityTemplateDetailById(id));
    }

    @ApiOperation("活动中查询添加推荐处方")
    @GetMapping("prescription/list")
    @ApiImplicitParams({@ApiImplicitParam(name = "name", value = "推荐方名称", required = false, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "agencyId", value = "互联网医院id", required = false, dataType = "int", paramType = "query")
    })
    @PreAuthorize("hasPermission(authenticated,'activity:prescription:list')")
    @Deprecated
    public ResponseEntity<List<PrescriptionRecomVO>> getPrescriptionRecomList(PrescriptionRecomQueryVO queryVO) {
        return ResponseEntity.ok(null);
    }

    @Deprecated
    @PostMapping("/addOrUpdate")
    @PreAuthorize("hasPermission(authenticated,'activity:template:add')")
    public ResponseEntity<ActivityRelationMsgVO> addOrUpdate(@RequestBody @Validated ActivityTemplateDTO activityTemplateDTO) throws BusinessException {
        return ResponseEntity.ok(null);
    }
}