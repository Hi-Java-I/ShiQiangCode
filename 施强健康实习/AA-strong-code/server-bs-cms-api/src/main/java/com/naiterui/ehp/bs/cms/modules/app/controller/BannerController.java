package com.naiterui.ehp.bs.cms.modules.app.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.app.service.BannerService;
import com.naiterui.ehp.bs.cms.modules.app.vo.BannerInfoVO;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.io.IOException;

/**
 * app管理banner展示
 */
@Slf4j
@Validated
@Api(tags = "app管理banner展示")
@RestController
@RequestMapping("app/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;
    @Autowired
    private IDoctorService doctorService;

    @SysLog("修改banner")
    @PostMapping("/modifyBanner")
    @ApiOperation("添加/修改banner")
    @PreAuthorize("hasPermission(authenticated,'maintain:unit:list')")
    public ResponseEntity<Long> modifyBanner(@RequestBody BannerInfoVO modifyBanner,@RequestParam("operator") String operator) throws BusinessException {
        log.info("资源位添加/修改 body:{}",modifyBanner);
        Long id= bannerService.saveOrUpdate(modifyBanner,  operator);
        return ResponseEntity.ok(id);
    }

    /**
     * 列表
     */
    @SysLog("资源位列表")
    @GetMapping("/list")
    @ApiOperation("资源位列表")
    public ResponseEntity<com.naiterui.ehp.bs.cms.common.utils.PageVO<BannerInfoVO>> list(PageParamsVO pageParamsVO, BannerInfoVO bannerInfoVO) {
        log.info("资源位列表 pageParamsVO:BannerInfoVO: ",pageParamsVO+","+bannerInfoVO);
        PageVO<BannerInfoVO> page =  this.bannerService.queryPage(pageParamsVO, bannerInfoVO);
        return ResponseEntity.ok(page);
    }

    @SysLog("查询资源位明细")
    @PostMapping("/detailInfo")
    @ApiOperation("查询资源位明细")
    @PreAuthorize("hasPermission(authenticated,'maintain:unit:list')")
    public ResponseEntity<BannerInfoVO> detailInfo( @RequestParam("operator") Long id)  {
        log.info("查询资源位明细 id: ",id);
        BannerInfoVO infoVO=bannerService.detail(id);
        return ResponseEntity.ok(infoVO);
    }

    @ApiOperation("资源位上传图片：type= 9")
    @PostMapping("/upload/{type}")
    public ResponseEntity<String> upload(@NotNull(message = "上传文件不能为null") MultipartFile file,
                                         @PathVariable int type) throws IOException {
        String url = this.doctorService.uploadFileBanner(0l, type, file);
        return ResponseEntity.ok(url);
    }

}
