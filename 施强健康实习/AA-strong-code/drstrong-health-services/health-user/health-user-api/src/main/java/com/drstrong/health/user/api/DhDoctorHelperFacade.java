package com.drstrong.health.user.api;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.HelperBindDoctorDTO;
import com.drstrong.health.user.dto.HelperBindInfoDTO;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * huangpeng
 * 2023/7/27 17:08
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/doctor/helper")
@Api(tags = "医生辅助账号相关的API")
public interface DhDoctorHelperFacade {

    @ApiOperation(value = "辅助账号登录验证", httpMethod = "POST")
    @PostMapping("/login/verify")
    CommonResponse<DoctorHelperInfoVO> loginVerify(@RequestParam("userName") String userName, @RequestParam("password") String password);


    @ApiOperation(value = "根据手机批量获取医生辅助号", httpMethod = "POST")
    @PostMapping("/queryByPhones")
    Result<List<DoctorHelperInfoVO>> queryByPhones(@RequestBody List<String> phones);


    @ApiOperation(value = "根据手机批量查询辅助号是否绑定医生", httpMethod = "POST")
    @PostMapping("/queryIfBindDoctorByPhones")
    Result<List<HelperBindInfoDTO>> queryIfBindDoctorByPhones(@RequestBody List<String> phones);


    @ApiOperation(value = "辅助号批量绑定医生", httpMethod = "POST")
    @PostMapping("/batchBindDoctor")
    Result<Boolean> batchBindDoctor(@RequestBody @Valid List<HelperBindDoctorDTO> bindDoctorList);


    @ApiOperation(value = "根据用户中心id查询辅助号", httpMethod = "GET")
    @GetMapping("/queryByUcUserId")
    Result<DoctorHelperInfoVO> queryByUcUserId(@RequestParam("ucUserId") Long ucUserId);


    @ApiOperation(value = "根据用户中心id查询辅助号", httpMethod = "GET")
    @GetMapping("/queryByUcUserIdList")
    Result<List<DoctorHelperInfoVO>> queryByUcUserIdList(@RequestParam("ucUserIdList") List<Long> ucUserIdList);


    @ApiOperation(value = "根据id查询辅助号", httpMethod = "GET")
    @GetMapping("/queryById")
    Result<DoctorHelperInfoVO> queryById(@RequestParam("ucUserId") Long id);


    @PostMapping("/update-account-status")
    @ApiOperation(value = "更新账号状态")
    Result<Void> updateAccountStatus(@RequestParam("phone") String phone, @RequestParam("accountStatus") Integer accountStatus);


    @ApiOperation(value = "根据医生id查询绑定辅助号信息", httpMethod = "GET")
    @GetMapping("/queryBindHelperByUcDoctorId")
    Result<List<DoctorHelperInfoVO>> queryHelperInfoByUcDoctorId(@RequestParam("accountStatus") Long ucDoctorId);
}
