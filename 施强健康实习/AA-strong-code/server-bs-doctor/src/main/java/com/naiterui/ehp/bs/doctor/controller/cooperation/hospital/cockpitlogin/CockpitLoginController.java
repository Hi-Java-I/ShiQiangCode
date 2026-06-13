package com.naiterui.ehp.bs.doctor.controller.cooperation.hospital.cockpitlogin;

import cn.strong.common.base.Result;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.UserLoginInfoVO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.databoard.UserRoleVO;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.UserAuthConfigFacade;
import com.naiterui.ehp.bs.doctor.facade.cooperation.hospital.UserRoleFeignClientFacade;
import com.naiterui.ehp.bs.doctor.request.cooperation.hospital.UserLoginRequest;
import io.swagger.annotations.ApiOperation;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/19
 * Time: 10:14
 * @author Administrator
 */
@Slf4j
@RestController
@RequestMapping("/cockpitLogin")
@Validated
public class CockpitLoginController {

    @Resource
    private UserAuthConfigFacade userAuthConfigFacade;

    @Resource
    private UserRoleFeignClientFacade userRoleFeignClientFacade;


    @ApiOperation("合作医院-医院列表筛选")
    @PostMapping("/getLoginUserConfigInfo")
    @ResponseBody
    public Result<UserLoginInfoVO> getUserLoginConfigList(@RequestBody @Valid UserLoginRequest userLoginRequest){
        return Result.ok(userAuthConfigFacade.getLoginUserConfigInfo(userLoginRequest.getOrgId(), userLoginRequest.getUcUserId()));
    }


    @ApiOperation("根据乐桃的用户id查询对应的角色列表")
    @PostMapping("/getUserRoleListByUcUserId")
    @ResponseBody
    public Result<List<UserRoleVO>> getUserRoleList(@RequestBody @Valid UserLoginRequest userLoginRequest){
        return Result.ok(userRoleFeignClientFacade.getUserRoleList(userLoginRequest.getOrgId(), userLoginRequest.getUcUserId()));
    }
}
