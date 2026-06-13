package com.drstrong.health.assistant.feign;

import com.drstrong.health.assistant.bo.DoctorPageBO;
import com.drstrong.health.assistant.bo.UserDetailBO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.exception.BusinessException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

/**
 * @author liping
 * @since 2022/5/30
 */
@FeignClient(name = ServiceNameConstants.CMS)
public interface ICmsFeignClient {

    /**
     * 查询就医记录详情
     * @param id
     * @return
     * @throws BusinessException
     */
    @GetMapping("/inner/user/doctor/doctorList")
    List<DoctorPageBO> doctorList(@RequestParam("list") List<Long>id) throws BusinessException;


    @GetMapping("/inner/user/doctor/userList")
    List<UserDetailBO> userList(@RequestParam("list") List<Long>id) throws BusinessException;

    @GetMapping("/inner/city/handleDepartmentId")
    Set<Long> handleDepartmentId(@RequestParam("departmentId") Long departmentId);

    @GetMapping("/inner/city/handleCityId")
    Set<Long> handleCityId(@RequestParam("cityId") Long cityId);
}
