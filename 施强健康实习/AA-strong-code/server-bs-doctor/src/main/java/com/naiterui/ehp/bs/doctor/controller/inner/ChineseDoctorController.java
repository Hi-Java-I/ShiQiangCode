package com.naiterui.ehp.bs.doctor.controller.inner;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.service.IChineseDoctorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@Api(value = "中医信息")
@RestController
@RequestMapping("inner/chinese/doctor")
public class ChineseDoctorController {

    @Autowired
    private IChineseDoctorService chineseDoctorService;

    @ApiOperation(value = "是否中医")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query")})
    @GetMapping("/ifChinese")
    @ResponseBody
    public ResponseVO<Boolean> ifChinese(Long doctorId) {
        Assert.notNull(doctorId);
        return PublicService.returnResponseVO(chineseDoctorService.ifChinese(doctorId));
    }

    @ApiOperation(value = "医生姓名批量查询")
    @GetMapping("/names")
    @ResponseBody
    public ResponseVO<Map<Long,String>> doctorNames(@RequestParam("doctorIds") Set<Long> doctorIds) {
        Assert.notEmpty(doctorIds);
        return PublicService.returnResponseVO(chineseDoctorService.doctorNames(doctorIds));
    }

}
