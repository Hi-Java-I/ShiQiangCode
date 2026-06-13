package com.naiterui.ehp.bs.cms.modules.maintain.controller;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.maintain.service.RepresentDoctorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * <pre>
 * 报表相关接口
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/4/21 下午6:06
 * @since 1.0.0
 */
@Slf4j
@Validated
@Api(tags = "医药代表和医生")
@RestController
@RequestMapping("maintain/redoctor")
public class RepresentDoctorController {

    @Autowired
    private RepresentDoctorService representDoctorService;

    @PostMapping("/saveRepresentDoctor")
    @ApiOperation("上传医药代表和医生关系")
    @PreAuthorize("hasPermission(authenticated,'upload:doctor:assistant')")
    public ResponseEntity saveRepresentDoctor(MultipartFile file) throws IOException, BusinessException {
        log.info("上传医药代表和医生关系开始");
        representDoctorService.saveRepresentDoctor(file);
        log.info("上传医药代表和医生关系结束");
        return ResponseEntity.ok();
    }

}
