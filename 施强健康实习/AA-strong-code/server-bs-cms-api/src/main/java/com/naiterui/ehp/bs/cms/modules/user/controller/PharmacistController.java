package com.naiterui.ehp.bs.cms.modules.user.controller;

import java.io.IOException;

import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.user.service.IPharmacistService;
import com.naiterui.ehp.bs.cms.modules.user.vo.PharmacistVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordInfoVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;


@RestController
@Api(tags = "药师管理")
@RequestMapping("/user/pharmacis")
public class PharmacistController {

    @Autowired
    private IPharmacistService pharmacistService;

    /**
     * 药师列表
     */
    @SysLog("药师列表")
    @GetMapping("/list")
    @ApiOperation("药师列表")
    @PreAuthorize("hasPermission(authenticated,'user:pharmacis:list')")
    public ResponseEntity<PageVO<PharmacistVO>> list(PageParamsVO pageParamsVO, PharmacistVO pharmacistVO) {
        PageVO<PharmacistVO> page = this.pharmacistService.queryPage(pageParamsVO, pharmacistVO);
        return ResponseEntity.ok(page);
    }

    @SysLog("获取完善药师备案信息")
    @GetMapping("/record")
    @PreAuthorize("hasPermission(authenticated,'user:pharmacis:record')")
    public ResponseEntity<RecordInfoVO> recordInfo(Long pharmacistId) {
        RecordInfoVO recordInfoVO = this.pharmacistService.recordInfo(pharmacistId);
        return ResponseEntity.ok(recordInfoVO);
    }

    @SysLog("完善药师备案信息")
    @PostMapping("/record")
    @PreAuthorize("hasPermission(authenticated,'user:pharmacis:record')")
    public ResponseEntity<Void> updateRecordInfo(@RequestBody RecordInfoVO recordInfoVO) throws BusinessException {
        this.pharmacistService.updateRecordInfo(recordInfoVO);
        return ResponseEntity.ok();
    }

    @PostMapping("/upload/{type}")
    @PreAuthorize("hasPermission(authenticated,'user:pharmacis:record')")
    public ResponseEntity<String> upload(@NotNull(message = "上传文件不能为null") MultipartFile file, @PathVariable int type) throws IOException {
        String url = this.pharmacistService.uploadFile(type, file);
        return ResponseEntity.ok(url);
    }

}
