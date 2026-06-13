package com.naiterui.ehp.bs.cms.modules.inner.controller;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorDetailsVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RequestMapping("inner/cms/doctor")
@RestController
public class InnerDoctorInfoController {

    @Resource
    private IDoctorService doctorService;

    @PostMapping("/details")
    public Result<List<DoctorDetailsVO>> details(@RequestBody List<Long> doctorIds) {
        List<DoctorDetailsVO> doctorDetailsVO = doctorService.details(doctorIds);
        return Result.success(doctorDetailsVO);
    }
}
