package com.naiterui.ehp.bs.cms.modules.recommend.controller;

import cn.hutool.core.bean.BeanUtil;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IMedicationRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.*;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 处方列表
 *
 * @author guoyongxiang
 * @date 2019-06-18 15:15
 * @since 1.0.0
 */
@Validated
@Api(tags = "处方")
@RestController
@RequestMapping("medication/recom")
public class MedicationRecomController {

    @Autowired
    private IMedicationRecomService medicationRecomService;

    /**
     * 列表
     */
    @ApiOperation("处方列表")
    @SysLog("处方列表")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'medication:recom:list')")
    public ResponseEntity<PageVO<MedicationRecomNewVO>> list(PageParamsVO pageParamsVO, MedicationRecomVO recom) throws BusinessException {
        PageVO<MedicationRecomVO> page = this.medicationRecomService.queryPage(pageParamsVO, recom);
        List<MedicationRecomNewVO> collect = page.getList().stream().map(x -> BeanUtil.toBean(x, MedicationRecomNewVO.class)).collect(Collectors.toList());
        PageVO<MedicationRecomNewVO> pageVO = new PageVO<>(collect, page.getTotalCount(), (int) page.getPageSize(), (int) page.getCurrPage());
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("处方列表导出信息")
    @SysLog("处方列表导出")
    @GetMapping("/export")
    @PreAuthorize("hasPermission(authenticated,'medication:recom:export')")
    public void export(PageParamsVO pageParamsVO, MedicationRecomVO recom, HttpServletResponse response) throws Exception {
          this.medicationRecomService.export(pageParamsVO,recom,response);
    }

    /**
     * 处方收录列表
     */
    @ApiOperation("处方收录列表")
    @SysLog("处方收录列表")
    @GetMapping("/includedList")
    @PreAuthorize("hasPermission(authenticated,'medication:recom:list')")
    public ResponseEntity<PageVO<MedicationRecomVO>> includedList(PageParamsVO pageParamsVO, MedicationRecomVO recom) {
        PageVO<MedicationRecomVO> page = this.medicationRecomService.queryIncludedPage(pageParamsVO, recom);
        return ResponseEntity.ok(page);
    }

    /**
     * 列表
     */
    @ApiOperation("健康辅助方列表")
    @SysLog("健康辅助方列表")
    @GetMapping("/healthPreList")
//    @PreAuthorize("hasPermission(authenticated,'medication:recom:list')")
    public ResponseEntity<PageVO<MedicationRecomVO>> healthPreList(PageParamsVO pageParamsVO, MedicationRecomVO recom) {
        PageVO<MedicationRecomVO> page = this.medicationRecomService.queryHealthPage(pageParamsVO, recom);
        return ResponseEntity.ok(page);
    }

    @ApiOperation("处方收录详情")
    @SysLog("处方收录详情")
    @GetMapping("/includedDetail")
    @PreAuthorize("hasPermission(authenticated,'medication:recom:detail')")
    public ResponseEntity<MedicationRecomDetailVO> includedDetail(@RequestParam("recomId") Long recomId, @RequestParam(value = "instanceBusinessType", required = false, defaultValue = "0") Integer instanceBusinessType) {
        MedicationRecomDetailVO detailVO = this.medicationRecomService.queryincludedDetail(recomId, instanceBusinessType);
        return ResponseEntity.ok(detailVO);
    }

    @ApiOperation("处方详情")
    @SysLog("处方详情")
    @GetMapping("/detail")
    @PreAuthorize("hasPermission(authenticated,'medication:recom:detail')")
    public ResponseEntity<MedicationRecomDetailVO> detail(Long recomId) {
        MedicationRecomDetailVO detailVO = this.medicationRecomService.queryDetail(recomId);
        return ResponseEntity.ok(detailVO);
    }

    @ApiOperation("健康辅助方详情")
    @SysLog("健康辅助方详情")
    @GetMapping("/healthPredetail")
    @PreAuthorize("hasPermission(authenticated,'medication:recom:detail')")
    public ResponseEntity<HealthPrescriptionVO> healthPredetail(Long recomId) {
        HealthPrescriptionVO detailVO = this.medicationRecomService.queryHealthDetail(recomId);
        return ResponseEntity.ok(detailVO);
    }

    @ApiOperation("处方审核")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "recomId", value = "处方ID", dataType = "long", paramType = "form", required = true),
            @ApiImplicitParam(name = "status", value = "审核状态(1:通过,2:不通过)", dataType = "int", paramType = "form", required = true),
            @ApiImplicitParam(name = "signPwd", value = "签名密码", dataType = "String", paramType = "form", required = true),
            @ApiImplicitParam(name = "remark", value = "操作备注(不通过时原因必填)", dataType = "String", paramType = "form", required = false)
    })

    @SysLog("处方审核")
    @PostMapping("audit")
    @PreAuthorize("hasPermission(authenticated,'medication:recom:audit')")
    public ResponseEntity<Void> audit(Long recomId, Integer status, String remark, Integer force, String signPwd) throws BusinessException {
        Long userId = UserUtils.getUser().getId();
        medicationRecomService.audit(userId, recomId, status, remark, force, signPwd);
        return ResponseEntity.ok();
    }

    @ApiOperation("校验药师身份")
    @SysLog("校验药师身份")
    @GetMapping("verify/identity")
    public ResponseEntity<VerifyIdentityVO> verifyIdentity() {
        Long userId = UserUtils.getUser().getId();
        VerifyIdentityVO identityVO = medicationRecomService.verifyIdentity(userId);
        return ResponseEntity.ok(identityVO);
    }

    @ApiOperation("设置药师身份")
    @SysLog("设置药师身份")
    @PostMapping("identity/{pharmacistId}/{idCard}")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pharmacistId", value = "药师ID", dataType = "long", paramType = "path", required = true),
            @ApiImplicitParam(name = "idCard", value = "身份证号", dataType = "string", paramType = "path", required = true)
    })
    public ResponseEntity<Void> setIdentity(@PathVariable Long pharmacistId, @PathVariable String idCard) throws BusinessException {
        Long userId = UserUtils.getUser().getId();
        medicationRecomService.setIdentity(userId, pharmacistId, idCard);
        return ResponseEntity.ok();
    }

}
