package com.drstrong.health.order.remote.old;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.HospitalShippingAddressDTO;
import com.drstrong.health.order.model.request.DoctorQueryRequest;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author huangpeng
 * @description 医生服务远程接口
 * @since 2024/2/28
 */
@FeignClient(name = ServiceNameConstants.DOCTOR, configuration = FeignConfiguration.class)
public interface IDoctorFeignClient {

    @PostMapping("user/getDoctorInfoByIds")
    @ApiOperation("根据医生ID获取医生信息")
    ResponseVO<DoctorInfoVO> getDoctorInfoByIds(@RequestBody DoctorQueryRequest doctorQueryRequest);

    @PostMapping("user/getDoctorInfoByNameV2")
    @ApiOperation("根据医生名称获取医生信息（精确查询）")
    ResponseVO<DoctorInfoVO> getDoctorInfoByIdName(@RequestBody DoctorQueryRequest doctorQueryRequest);

    @GetMapping("/inner/team/getTeamIdByDoctorId")
    Long getTeamIdByDoctorId(@RequestParam("doctorId") Long doctorId);

    /**
     * 获取合作医院的发货地址
     *
     * @param hospitalId 医院id（dr_hospital表的id）
     * @return
     */
    @GetMapping("/inner/cooperation/hospital/getHospitalShippingAddress")
    HospitalShippingAddressDTO getHospitalShippingAddress(@RequestParam("hospitalId") Long hospitalId);
}
