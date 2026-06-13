package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital.dataconfig;

import cn.strong.common.base.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DepartmentDataConfigVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DoctorInfoDataConfigVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.HospitalDataConfigVO;
import com.naiterui.ehp.bs.doctor.enums.UseStatusEnum;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationDepartmentDataConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationDoctorDataConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalDataConfigFacade;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.DataConfigUseStateRequest;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.HospitalDataConfigRequest;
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
@RequestMapping("/cooperation/dataconfig")
@Validated
public class CooperationHospitalDataConfigController {

    @Resource
    private CooperationHospitalDataConfigFacade cooperationHospitalDataConfigFacade;

    @Resource
    private CooperationDepartmentDataConfigFacade cooperationDepartmentDataConfigFacade;

    @Resource
    private CooperationDoctorDataConfigFacade cooperationDoctorDataConfigFacade;

    @ApiOperation("数据配置-合作医院列表")
    @GetMapping("/hospital/list")
    @ResponseBody
    public Result<List<HospitalDataConfigVO>> getHospitalDataConfigList(String hospitalName){
      return Result.ok(cooperationHospitalDataConfigFacade.getHospitalInfoList(UserUtil.getUserId(), hospitalName));
    }

    @ApiOperation("数据配置-合作医院列表(启用记录)")
    @GetMapping("/hospital/openRecord/list")
    @ResponseBody
    public Result<List<HospitalDataConfigVO>> getHospitalOpenRecordList(String hospitalName){
        return Result.ok(cooperationHospitalDataConfigFacade.getHospitalOpenRecordList(UserUtil.getUserId(), hospitalName));
    }

    @ApiOperation("数据配置-合作科室列表")
    @GetMapping("/department/list")
    @ResponseBody
    public Result<List<DepartmentDataConfigVO>> getHospitalDepartmentDataConfigList(String departmentName){
        return Result.ok(cooperationDepartmentDataConfigFacade.getHospitalDepartmentDataConfigList(UserUtil.getUserId(), departmentName));
    }

    @ApiOperation("数据配置-合作科室列表(启用记录)")
    @GetMapping("/department/openRecord/list")
    @ResponseBody
    public Result<List<DepartmentDataConfigVO>> getDepartmentOpenRecordList(String departmentName){
        return Result.ok(cooperationDepartmentDataConfigFacade.getDepartmentOpenRecordList(UserUtil.getUserId(), departmentName));
    }

    @ApiOperation("数据配置-合作医生列表")
    @GetMapping("/doctor/list")
    @ResponseBody
    public Result<List<DoctorInfoDataConfigVO>> getDoctorDataConfigList(String doctorName){
        return Result.ok(cooperationDoctorDataConfigFacade.getDoctorDataConfigList(UserUtil.getUserId(), doctorName));
    }

    @ApiOperation("数据配置-合作医生列表(启用记录)")
    @GetMapping("/doctor/openRecord/list")
    @ResponseBody
    public Result<List<DoctorInfoDataConfigVO>> getDoctorOpenRecordList(String doctorName){
        return Result.ok(cooperationDoctorDataConfigFacade.getDoctorOpenRecordList(UserUtil.getUserId(), doctorName));
    }

    @ApiOperation("数据配置-配置保存")
    @PostMapping("/saveDataConfig")
    @ResponseBody
    public Result<Boolean> saveHospitalDataConfig(@RequestBody @Valid HospitalDataConfigRequest hospitalDataConfigRequest){
        cooperationHospitalDataConfigFacade.saveHospitalDataConfig(UserUtil.getUserId(), hospitalDataConfigRequest.getDataConfigDetailRequestList(), hospitalDataConfigRequest.getConfigType());
        return Result.ok(Boolean.TRUE);
    }

    @ApiOperation("数据配置-(全部)停用)")
    @PostMapping("/closeDataConfig")
    @ResponseBody
    public Result<Boolean> updateHospitalDataConfigUseState(@RequestBody @Valid DataConfigUseStateRequest dataConfigUseStateRequest){
        cooperationHospitalDataConfigFacade.updateHospitalDataConfigUseState(dataConfigUseStateRequest, UserUtil.getUserId(), UseStatusEnum.CLOSE.getCode());
        return Result.ok(Boolean.TRUE);
    }

}
