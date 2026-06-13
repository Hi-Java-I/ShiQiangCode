package com.naiterui.ehp.bs.cms.modules.file.controller;


import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.modules.file.dto.DoctorResourceFileSearchDTO;
import com.naiterui.ehp.bs.cms.modules.file.service.IDoctorResourceFileService;
import com.naiterui.ehp.bs.cms.modules.file.vo.DoctorResourceFileVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * <p>
 * 医生端资源文件 前端控制器
 * </p>
 *
 * @author lx
 * @since 2023-01-03
 */
@RestController
@RequestMapping("/file/doctor-resource-file")
public class DoctorResourceFileController {
    @Autowired
    IDoctorResourceFileService iDoctorResourceFileService;

    @PostMapping("page")
    @PreAuthorize("hasPermission(authenticated,'doctor:resource:file:page')")
    public Result<PageResult<DoctorResourceFileVO>> pageDoctorResourceFile(@RequestBody @Valid DoctorResourceFileSearchDTO searchDTO) {
        return iDoctorResourceFileService.pageDoctorResourceFile(searchDTO);
    }
}
