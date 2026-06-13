package com.naiterui.ehp.bs.cms.modules.user.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AuthDataStatusEnum;
import com.drstrong.health.common.enums.IdentityCardExpireStatusEnum;
import com.drstrong.health.common.enums.RecordDataStatusEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.CancelFacade;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.doctor.DoctorAuditParamBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorInfoParamBO;
import com.naiterui.ehp.bp.bo.doctor.RecordParamAuditBO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.controller.AbstractController;
import com.naiterui.ehp.bs.cms.common.enums.DoctorTitleEnum;
import com.naiterui.ehp.bs.cms.common.enums.HospitalLevelEnum;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.common.service.ICityService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.CityVO;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DoctorVO;
import com.naiterui.ehp.bs.cms.modules.taxation.vo.StatusVO;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.ExistFailureReasonsBO;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.ModifyReson;
import com.naiterui.ehp.bs.cms.modules.user.feign.DoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.user.request.SearchDoctorRequest;
import com.naiterui.ehp.bs.cms.modules.user.request.DoctorInfoRequest;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorAuthDetailsVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorDetailsVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorPageVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.StandardDictVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Api(tags = "医生管理")
@Slf4j
@AllArgsConstructor
@RestController
@RequestMapping("/user/doctor")
public class DoctorController extends AbstractController {

    private final IDoctorService doctorService;
    private final DoctorFeignClient doctorFeignClient;
    private final ICityService cityService;

    @Resource
    private CancelFacade cancelFacade;

    /**
     * 列表
     */
    @SysLog("医生列表")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:list')")
    public ResponseEntity<PageVO<DoctorPageVO>> list(PageParamsVO pageParamsVO, DoctorPageVO doctorVO) {
        PageVO<DoctorPageVO> page = this.doctorService.queryPage(pageParamsVO, doctorVO);
        return ResponseEntity.ok(page);
    }

    @SysLog("获取所有的医生数据")
    @GetMapping("/allList")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:list')")
    public ResponseEntity<List<DoctorVO>> allList(String name){
        List<DoctorVO> list = this.doctorService.findList(name, Collections.emptyList());
        return ResponseEntity.ok(list);
    }

    @SysLog("医生详情")
    @GetMapping("/{doctorId}")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:list')")
    public ResponseEntity<DoctorDetailsVO> get(@PathVariable("doctorId") Long doctorId) {
        DoctorDetailsVO doctorDetailsVO = this.doctorService.getDoctorDetailsVO(doctorId);
        return ResponseEntity.ok(doctorDetailsVO);
    }

    @SysLog("医生认证审核详情")
    @GetMapping("/audit/{doctorId}")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:list')")
    public ResponseEntity<DoctorAuthDetailsVO> getDoctorAuditDetailsVO(@PathVariable("doctorId") Long doctorId) throws BusinessException {
        DoctorAuthDetailsVO doctorAuditDetailsVO = this.doctorService.getDoctorAuditDetailsVO(doctorId, true);
        return ResponseEntity.ok(doctorAuditDetailsVO);
    }

    @SysLog("医生认证")
    @PostMapping("/audit/auth")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:audit')")
    public ResponseEntity<Void> authAudit(@RequestBody DoctorAuditParamBO param) throws BusinessException {
        this.doctorFeignClient.authAudit(param);
        return ResponseEntity.ok();
    }

    @SysLog("医生暂存")
    @PostMapping("/audit/store")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:store')")
    public ResponseEntity<Void> authStore(@Valid @RequestBody DoctorInfoParamBO paramBO) throws BusinessException {
        this.doctorFeignClient.authStore(paramBO);
        return ResponseEntity.ok();
    }

    @SysLog("医生认证审核")
    @PostMapping("/audit/auth/record")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:audit')")
    public ResponseEntity<Void> authAuditNew(@Valid @RequestBody DoctorInfoRequest doctorInfoRequest) throws BusinessException {
        this.doctorService.authAuditNew(doctorInfoRequest);
        return ResponseEntity.ok();
    }

    @SysLog("医生备案")
    @PostMapping("/audit/record")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:record')")
    public ResponseEntity<Void> recordAudit(@RequestBody RecordParamAuditBO body) throws BusinessException {
        this.doctorFeignClient.recordAudit(body);
        return ResponseEntity.ok();
    }

    @SysLog("获取完善医师备案信息")
    @GetMapping("/record/{doctorId}")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:record')")
    public ResponseEntity<RecordInfoVO> recordInfo(@PathVariable Long doctorId) {
        RecordInfoVO recordInfoVO = this.doctorService.recordInfo(doctorId, true);
        return ResponseEntity.ok(recordInfoVO);
    }

    @SysLog("完善医师备案信息")
    @PostMapping("/record")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:record')")
    public ResponseEntity<Void> updateRecordInfo(@RequestBody RecordInfoVO recordInfoVO) throws BusinessException {
        this.doctorService.updateRecordInfo(recordInfoVO);
        return ResponseEntity.ok();
    }

    @SysLog("修改医生账号状态")
    @ApiOperation("修改医生账号状态")
    @GetMapping("/{doctorId}/{status}")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:status')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生ID", dataType = "long", paramType = "path", required = true),
            @ApiImplicitParam(name = "status", value = "状态 0:正常，1:禁用", dataType = "String", paramType = "path", required = true)
    })
    public ResponseEntity<Void> accountStatus(@PathVariable("doctorId") Long doctorId,
                                              @PathVariable("status")
                                              @Max(value = 1, message = "状态不正确")
                                              @Min(value = 0, message = "状态不正确") Integer status) throws BusinessException {
        this.doctorFeignClient.accountStatus(doctorId, status);
        return ResponseEntity.ok();
    }

    /**
     * 城市选择
     */
    @SysLog("城市选择")
    @GetMapping("/city/list")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:record')")
    public ResponseEntity<List<CityVO>> queryCityList() {
        List<CityVO> list = this.cityService.queryCityList();
        return ResponseEntity.ok(list);
    }

    /**
     * 民族
     */
    @SysLog("民族")
    @GetMapping("/standard/list")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:record')")
    public ResponseEntity<List<StandardDictVO>> getStandardDict() {
        return ResponseEntity.ok(doctorService.getStandardDict());
    }

    @PostMapping("/upload/{doctorId}/{type}")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:record')")
    public ResponseEntity<String> upload(@NotNull(message = "上传文件不能为null") MultipartFile file, @PathVariable Long doctorId,
                                         @PathVariable int type) throws IOException {
        String url = this.doctorService.uploadFile(doctorId, type, file);
        return ResponseEntity.ok(url);
    }

    @ApiOperation("获取已有认证备案未通过原因")
    @GetMapping("/getExistFailureReasons")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:record')")
    public ResponseEntity<List<ExistFailureReasonsBO>> getExistFailureReasons(@RequestParam(value = "auditType", required = false) Integer auditType) {
        Integer type = Optional.ofNullable(auditType).orElse(1);
        List<ExistFailureReasonsBO> existFailureReasonList = this.doctorService.getFailureReasons(type);
        return ResponseEntity.ok(existFailureReasonList);
    }

    @ApiOperation("修改认证备案未通过原因")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "已有未通过原因id,有id:有value更新，无value删除；  无id新增", paramType = "query"),
            @ApiImplicitParam(name = "value", value = "已有未通过原因", paramType = "query")
    })
    @PostMapping("/modifyFailureReason")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:record')")
    public ResponseEntity modifyFailureReasons(@RequestBody ModifyReson modifyReson) throws BusinessException {
        Long id = modifyReson.getId();
        String value = modifyReson.getValue();
        Integer type = Optional.ofNullable(modifyReson.getAuditType()).orElse(1);
        log.info("修改认证备案未通过原因" + id + "_" + value + "_" + type);
        this.doctorService.modifyFailureReasons(id, value, type);
        return ResponseEntity.ok();
    }

    @ApiOperation("上传医生至监管平台")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorIdList", value = "医生", paramType = "query")
    })
    @PostMapping("/uploadToRecord")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:record')")
    public ResponseEntity uploadToRecord(@RequestBody List<Long> doctorIdList) throws BusinessException {
        log.info("上传医生至监管平台：" + JSON.toJSONString(doctorIdList));
        return this.doctorService.uploadToRecord(doctorIdList);
    }

    @ApiOperation("更新医生为同意备案")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorIdList", value = "医生", paramType = "query")
    })
    @PostMapping("/uploadToAgreeRecord")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:record')")
    public ResponseEntity uploadToAgreeRecord(@RequestBody List<Long> doctorIdList) throws BusinessException {
        log.info("更新医生为同意备案：" + JSON.toJSONString(doctorIdList));
        return this.doctorService.uploadToAgreeRecord(doctorIdList);
    }


    @ApiOperation("医生修改满意度开关")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生ID", dataType = "long", paramType = "path", required = true),
            @ApiImplicitParam(name = "evaluationFlag", value = "状态 0:正常，1:禁用", dataType = "String", paramType = "path", required = true)
    })
    @PostMapping("/modifyEvaluationFlag")
    @PreAuthorize("hasPermission(authenticated,'user:doctor:record')")
    public ResponseEntity modifyEvaluationFlag( Long doctorId,
                                               Integer evaluationFlag) throws BusinessException {
        log.info("医生修改满意度开关：{} {}",doctorId,evaluationFlag);
        return this.doctorService.modifyEvaluationFlag(doctorId,evaluationFlag);
    }

    @GetMapping("/hospital-level/all")
    @ApiOperation("获取执业医院等级枚举")
    public Result<List<StatusVO>> getHospitalLevelEnum() {
        List<StatusVO> statusVOList = Lists.newArrayListWithCapacity(HospitalLevelEnum.values().length);
        for (HospitalLevelEnum hospitalLevelEnum : HospitalLevelEnum.values()) {
            statusVOList.add(new StatusVO(hospitalLevelEnum.getCode(), hospitalLevelEnum.getMsg()));
        }
        return Result.success(statusVOList);
    }

    @GetMapping("/doctor-title/all")
    @ApiOperation("获取医生职称枚举")
    public Result<List<StatusVO>> getDoctorTitleEnum() {
        List<StatusVO> statusVOList = Lists.newArrayListWithCapacity(DoctorTitleEnum.values().length);
        for (DoctorTitleEnum doctorTitleEnum : DoctorTitleEnum.values()) {
            statusVOList.add(new StatusVO(doctorTitleEnum.getCode(), doctorTitleEnum.getMsg()));
        }
        return Result.success(statusVOList);
    }

    @PostMapping("/record/export")
    @ApiOperation("审核工作量导出")
    @PreAuthorize("hasPermission(authenticated,'user:record:export')")
    public void recordExport(HttpServletRequest request, HttpServletResponse response) throws Exception {
        doctorService.recordExport(request, response);
    }

    @PostMapping("/account/cancel")
    @ApiOperation("医生注销账号")
    @PreAuthorize("hasPermission(authenticated,'user:account:cancel')")
    public Result<Void> accountCancel(@RequestParam("ucUserId") Long ucUserId, @RequestParam("accountType") Integer accountType) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("用户ID不能为空！");
        Ensure.that(accountType).isNotNull().orThrowBusinessException("账号类型不能为空！");
        return cancelFacade.cancel(ucUserId, accountType);
    }

    @PostMapping("/account/recovery")
    @ApiOperation("医生恢复账号")
    @PreAuthorize("hasPermission(authenticated,'user:account:recovery')")
    public Result<Void> accountRecovery(@RequestParam("ucUserId") Long ucUserId, @RequestParam("accountType") Integer accountType) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("用户ID不能为空！");
        Ensure.that(accountType).isNotNull().orThrowBusinessException("账号类型不能为空！");
        return cancelFacade.recovery(ucUserId, accountType);
    }

    @GetMapping("/getAllAuthDataStatus")
    @ApiOperation("获取所有认证资料状态枚举")
    public Result<List<AuthDataStatusEnum>> getAllAuthDataStatus() {
        return Result.success(AuthDataStatusEnum.getAll());
    }

    @GetMapping("/getAllRecordDataStatus")
    @ApiOperation("获取所有备案资料状态枚举")
    public Result<List<RecordDataStatusEnum>> getAllRecordDataStatus() {
        return Result.success(RecordDataStatusEnum.getAll());
    }

    @GetMapping("/getAllIdentityCardExpireStatus")
    @ApiOperation("获取医生身份证到期枚举")
    public Result<List<IdentityCardExpireStatusEnum>> getAllIdentityCardExpireStatus() {
        return Result.success(IdentityCardExpireStatusEnum.getAllIdentityCardExpireStatusEnum());
    }

    @ApiOperation("根据科室，城市id，医生名搜索医生")
    @PostMapping("/getDoctorListByCityInfo")
    public ResponseEntity getDoctorListByCityInfo(@RequestBody SearchDoctorRequest request) {
        log.info("根据科室，城市id，医生名搜索医生：{}", request);
        return this.doctorService.getDoctorListByCityInfo(request);
    }

}
