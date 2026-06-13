package com.naiterui.ehp.bs.doctor.controller.inner;

import com.drstrong.health.common.dto.HospitalShippingAddressDTO;
import com.drstrong.health.common.dto.cooperationhospital.CooperationHospitalInfoDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.cooperation.CooperationHospitalDoctorInfoResponse;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalDoctorInfoDO;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.CooperationHospitalConfigFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author guoyongxiang
 * @date 2020/6/18 18:26
 * @since 1.0.0
 */
@RequestMapping("inner/cooperation/hospital")
@RestController
public class InnerCooperationHospitalController {

    @Autowired
    private CooperationHospitalConfigFacade cooperationHospitalConfigFacade;

    @PostMapping("getCooperationInfoByDoctorIds")
    public ResponseVO<Map<Long, List<DoctorCooperationInfoResponse>>> getCooperationInfoByDoctorIds(@RequestBody DoctorCooperationInfoRequest doctorCooperationInfoRequest) {
        return PublicService.returnResponseVO(cooperationHospitalConfigFacade.getCooperationInfoByDoctorIds(doctorCooperationInfoRequest));
    }

    @PostMapping("/getCooperationHospitalDoctorInfoByDoctorIds")
    public ResponseVO<List<CooperationHospitalDoctorInfoResponse>> getCooperationHospitalDoctorInfoByDoctorIds(@RequestBody DoctorCooperationInfoRequest doctorCooperationInfoRequest) {
        return PublicService.returnResponseVO(cooperationHospitalConfigFacade.getCooperationHospitalDoctorInfoByDoctorIds(doctorCooperationInfoRequest));
    }

    @GetMapping("/getCooperationHospital")
    public Result<CooperationHospitalInfoDTO> getCooperationHospitalByHospitalId(@RequestParam("hospitalId") Long hospitalId) {
        return Result.success(cooperationHospitalConfigFacade.getCooperationHospitalByHospitalId(hospitalId));
    }

    @GetMapping("/getCooperationDepartment")
    public Result<CooperationHospitalInfoDTO> getCooperationDepartmentByHospitalIdAndDepartId(@RequestParam("hospitalId") Long hospitalId, @RequestParam("departmentId") Long departmentId) {
        return Result.success(cooperationHospitalConfigFacade.getCooperationDepartmentByHospitalIdAndDepartId(hospitalId, departmentId));
    }

    /**
     * 获取合作医院的发货地址
     *
     * @param hospitalId 合作医院id
     * @return
     */
    @GetMapping("/getCooperationHospitalShippingAddress")
    public ResponseVO<HospitalShippingAddressDTO> getCooperationHospitalShippingAddress(@RequestParam("hospitalId") Long hospitalId) {
        return PublicService.returnResponseVO(cooperationHospitalConfigFacade.getCooperationHospitalShippingAddress(hospitalId));
    }

    /**
     * 获取合作医院的发货地址
     *
     * @param hospitalId 医院id（dr_hospital表的id）
     * @return
     */
    @GetMapping("/getHospitalShippingAddress")
    public ResponseVO<HospitalShippingAddressDTO> getHospitalShippingAddress(@RequestParam("hospitalId") Long hospitalId) {
        return PublicService.returnResponseVO(cooperationHospitalConfigFacade.getHospitalShippingAddress(hospitalId));
    }
}
