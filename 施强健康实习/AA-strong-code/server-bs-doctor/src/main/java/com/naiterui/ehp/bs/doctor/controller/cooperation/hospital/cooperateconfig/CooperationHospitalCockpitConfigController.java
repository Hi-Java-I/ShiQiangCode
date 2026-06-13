package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital.cooperateconfig;

import cn.strong.common.base.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DepartmentCockpitConfigInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DoctorCockpitConfigInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.HospitalCockpitConfigInfoVO;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalCockpitsShowConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.DepartmentCockpitConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.DoctorCockpitConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.HospitalCockpitConfigFacade;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.CooperateConfigBaseRequest;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 10:59
 * @author Administrator
 */
@Slf4j
@RestController
@RequestMapping("/cooperation/cooperateconfig")
@Validated
public class CooperationHospitalCockpitConfigController {

    @Resource
    private HospitalCockpitConfigFacade hospitalCockpitConfigFacade;

    @Resource
    private DepartmentCockpitConfigFacade departmentCockpitConfigFacade;

    @Resource
    private DoctorCockpitConfigFacade doctorCockpitConfigFacade;

    @Resource
    private CooperationHospitalCockpitsShowConfigFacade cooperationHospitalCockpitsShowConfigFacade;

    @ApiOperation("合作医院-配置-医院列表")
    @GetMapping("/hospital/list")
    @ResponseBody
    public Result<List<HospitalCockpitConfigInfoVO>> getHospitalList(String hospitalName){
       return Result.ok(hospitalCockpitConfigFacade.getHospitalConfigVOList(UserUtil.getUserId(), hospitalName));
    }

    @ApiOperation("合作医院-配置-医院科室列表")
    @GetMapping("/hospital/department/list")
    @ResponseBody
    public Result<List<DepartmentCockpitConfigInfoVO>> getHospitalDepartmentList(String departmentName){
        return Result.ok(departmentCockpitConfigFacade.getHospitalDepartmentList(UserUtil.getUserId(), departmentName));
    }

    @ApiOperation("合作医院-配置-医生列表")
    @GetMapping("/hospital/doctor/list")
    @ResponseBody
    public Result<List<DoctorCockpitConfigInfoVO>> getHospitalDoctorList(String doctorName){
        return Result.ok(doctorCockpitConfigFacade.getDoctorInfoVOList(UserUtil.getUserId(), doctorName));
    }

    @ApiOperation("合作医院-配置保存")
    @PostMapping("/hospital/saveCockpitsConfig")
    public Result<Boolean> saveCockpitsConfig(@RequestBody @Valid CooperateConfigBaseRequest cooperateConfigBaseRequest){
        cooperationHospitalCockpitsShowConfigFacade.saveCockpitsConfig(UserUtil.getUserId() ,cooperateConfigBaseRequest);
        return Result.ok(Boolean.TRUE);
    }
}
