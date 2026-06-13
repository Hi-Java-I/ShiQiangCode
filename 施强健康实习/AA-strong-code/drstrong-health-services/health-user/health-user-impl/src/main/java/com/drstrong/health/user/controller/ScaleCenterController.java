package com.drstrong.health.user.controller;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.dto.request.scale.ScaleCenterClickEventTraceRequest;
import com.drstrong.health.user.dto.request.scale.ScaleCenterRecordFillRequest;
import com.drstrong.health.user.dto.response.ScaleCenterRecordFillResponse;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.service.scale.center.IScaleCenterBaseService;
import com.drstrong.health.user.service.scale.center.IScaleCenterService;
import com.drstrong.health.user.vo.scale.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/16 15:21
 * @ClassName: ScaleCenterController
 * @Description : 量表中心Controller
 */
@RestController
@RequestMapping("/scale-center")
@Api("量表中心Controller")
public class ScaleCenterController {

    @Resource
    private IScaleCenterService scaleCenterService;

    @Resource
    private IScaleCenterBaseService scaleCenterBaseService;

    @ApiOperation("【患者端】量表测评——简单的测试量表")
    @GetMapping("/simpleTestScale")
    public Result<ScaleSimpleVO> simpleTestScale() {
        return Result.success(scaleCenterService.simpleTestScale(UserUtil.getRole(), UserUtil.getUserId()));
    }

    @ApiOperation("【患者端】量表测评——大家都在测列表")
    @GetMapping("/everyoneTestScale")
    public Result<ScaleCategoryVO> everyoneTestScale() {
        return Result.success(scaleCenterService.everyoneTestScale());
    }

    @ApiOperation("【患者端】量表测评——主题标签列表")
    @GetMapping("/topicDictList")
    public Result<List<ScaleCategoryVO>> topicDictList(@RequestParam("categoryCode") String categoryCode) {
        return Result.success(scaleCenterService.topicDictList(categoryCode));
    }

    @ApiOperation("【患者端】量表测评——为你精选列表")
    @GetMapping("/selectedListForYou")
    public Result<ScaleCategoryVO> selectedListForYou(@RequestParam(value = "doctorId", required = false) Long doctorId) {
        return Result.success(scaleCenterService.selectedListForYou(doctorId));
    }

    @ApiOperation("【患者端】量表测评——测评记录（分页）")
    @GetMapping("/queryScaleCenterResultList")
    public Result<PageResult<ScaleCenterResultVO>> queryScaleCenterResultList(@RequestParam(value = "patientId", required = false) Long patientId,
                                                                              @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                                                              @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        return Result.success(scaleCenterService.queryScaleCenterResultList(patientId, pageNum, pageSize));
    }

    @ApiOperation("量表测评——根据关键字搜索量表")
    @GetMapping("/searchScaleCenterBySearchKey")
    public Result<List<ScaleSimpleVO>> searchScaleCenterBySearchKey(@RequestParam(value = "roleId", required = false) Integer roleId,
                                                                    @RequestParam("searchKey") String searchKey) {
        if (ObjectUtil.isNull(roleId)) {
            roleId = UserUtil.getRole();
        }
        return Result.success(scaleCenterBaseService.searchScaleCenterBySearchKey(roleId, searchKey));
    }

    @ApiOperation("量表测评——根据分类编码查询量表信息")
    @GetMapping("/queryScaleCenterByCategoryCode")
    public Result<List<ScaleSimpleVO>> queryScaleCenterByCategoryCode(@RequestParam("categoryCode") String categoryCode) {
        return Result.success(scaleCenterBaseService.queryScaleCenterByCategoryCode(categoryCode));
    }

    @ApiOperation("量表测评——根据量表ID查询量表详情")
    @GetMapping("/queryScaleCenterDetailByScaleCenterId")
    public Result<ScaleCenterVO> queryScaleCenterDetailByScaleCenterId(@RequestParam("scaleCenterId") Long scaleCenterId) {
        return Result.success(scaleCenterBaseService.queryScaleCenterDetailByScaleCenterId(scaleCenterId));
    }

    @ApiOperation("【医生端】量表科室分类列表")
    @GetMapping("/queryDepartmentListForScaleCenter")
    public Result<List<ScaleDepartmentVO>> queryDepartmentListForScaleCenter(@RequestParam(value = "doctorId", required = false) Long doctorId) {
        return Result.success(scaleCenterService.queryDepartmentListForScaleCenter(doctorId));
    }

    @ApiOperation("【医生端】量表项目标签列表")
    @GetMapping("/queryProjectListForScaleCenter")
    public Result<List<ActivityJoinResponse>> queryProjectListForScaleCenter(@RequestParam(value = "doctorId", required = false) Long doctorId) {
        return Result.success(scaleCenterService.queryProjectListForScaleCenter(doctorId));
    }

    @ApiOperation("【患者端】填写量表中心量表记录")
    @PostMapping("/fillScaleCenterRecord")
    public Result<ScaleCenterRecordFillResponse> fillScaleCenterRecord(@RequestBody ScaleCenterRecordFillRequest request) {
        if (ObjectUtil.isNull(request.getWritingUserId()) || ObjectUtil.isNull(request.getWritingUserType())) {
            request.setWritingUserId(UserUtil.getUserId());
            request.setWritingUserType(UserUtil.getRole());
        }
        return Result.success(scaleCenterService.fillScaleCenterRecord(request));
    }

    @ApiOperation("【患者端】获取填写量表中心量表详情")
    @GetMapping("/fillScaleCenterRecordDetail")
    public Result<ScaleCenterRecordFillVO> fillScaleCenterRecordDetail(@RequestParam("scaleCenterId") Long scaleCenterId,
                                                                       @RequestParam("scaleResultId") Long scaleResultId) {
        return Result.success(scaleCenterService.fillScaleCenterRecordDetail(scaleCenterId, scaleResultId));
    }

    @ApiOperation("【患者端】根据scaleResultId获取填写记录")
    @GetMapping("/queryScaleResultById")
    public Result<ScaleCenterResultVO> queryScaleResultById(@RequestParam("scaleResultId") Long scaleResultId) {
        return Result.success(scaleCenterService.queryScaleResultById(scaleResultId));
    }

    @ApiOperation("【患者端】量表测评模块点击埋点")
    @PostMapping("/saveScaleCenterClickEventTrace")
    public Result<Void> saveScaleCenterClickEventTrace(@RequestBody ScaleCenterClickEventTraceRequest request) {
        scaleCenterService.saveScaleCenterClickEventTrace(request);
        return Result.success();
    }
}
