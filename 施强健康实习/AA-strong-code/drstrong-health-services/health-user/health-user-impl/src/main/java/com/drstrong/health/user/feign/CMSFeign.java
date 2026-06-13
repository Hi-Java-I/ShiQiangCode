package com.drstrong.health.user.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.doctor.DoctorDetailsVO;
import com.drstrong.health.user.vo.StatusVO;
import com.drstrong.health.user.vo.doctor.DoctorCityVO;
import com.drstrong.health.user.vo.doctor.DoctorDepartmentVO;
import com.drstrong.health.user.vo.doctor.SearchDoctorRequest;
import com.drstrong.health.user.vo.doctor.SearchDoctorResult;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;


@FeignClient(name = ServiceNameConstants.CMS)
public interface CMSFeign {

    @GetMapping("/survey/department/list")
    CMSResponseEntity<List<DoctorDepartmentVO>> departmentList();

    @GetMapping("/survey/department/list/new")
    CMSResponseEntity<List<DoctorDepartmentVO>> departmentListNew(@RequestParam("careerType") Integer careerType);

    @GetMapping("maintain/unit/getCity")
    CMSResponseEntity<List<DoctorCityVO>> getCity();


    @PostMapping("/user/doctor/getDoctorListByCityInfo")
    CMSResponseEntity<PageResult<SearchDoctorResult>> searchDoctor(@RequestBody SearchDoctorRequest request);


    @PostMapping("/inner/cms/doctor/details")
    Result<List<DoctorDetailsVO>> details(@RequestBody List<Long> doctorIds);

    /**
     * 根据医院和his对接类型 查医院信息
     * @param ids  医院id
     * @param type his对接类型
     * @return 医院信息
     */
    @GetMapping("/inner/hospital/list/config")
    Result<List<HospitalVO>> queryHospitalConfigByIdsAndType(@RequestParam("ids") Set<Long> ids, @RequestParam("type") String type);


    @GetMapping("/user/doctor/doctor-careerType/all")
    @ApiOperation("获取全部职业枚举")
    Result<List<StatusVO>> getDoctorCareerTypeEnum();

}
