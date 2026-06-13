package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital.databoard;

import cn.strong.common.base.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DepartmentInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.DoctorSimpleInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.HospitalInfoVO;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalDataBoardFacade;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;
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
@RequestMapping("/cooperation/databoard")
@Validated
public class CooperationHospitalDataBoardController {

    @Resource
    private CooperationHospitalDataBoardFacade cooperationHospitalDataBoardFacade;

    @ApiOperation("合作医院-医院列表筛选")
    @GetMapping("/hospital/list")
    @ResponseBody
    public Result<List<HospitalInfoVO>> getHospitalList(String hospitalName){
      return Result.ok(cooperationHospitalDataBoardFacade.getHospitalInfoList(UserUtil.getUserId(), hospitalName));
    }


    @ApiOperation("合作医院-医院-科室列表筛选")
    @GetMapping("/hospital/department/list")
    @ResponseBody
    public Result<List<DepartmentInfoVO>> getHospitalDepartmentList(String departmentName){
        return Result.ok(cooperationHospitalDataBoardFacade.getHospitalDepartmentList(UserUtil.getUserId(), departmentName));
    }

    @ApiOperation("合作医院-医生列表筛选")
    @GetMapping("/hospital/doctor/list")
    @ResponseBody
    public Result<List<DoctorSimpleInfoVO>> getHospitalDoctorList(String doctorName){
        return Result.ok(cooperationHospitalDataBoardFacade.getDoctorInfoList(UserUtil.getUserId(), doctorName));
    }

}
