package com.naiterui.ehp.bs.doctor.controller;


import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.DrAuthorizeSignService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
* 医生签名授权表
* @author zzw
* @date 2021-12-08 14:47:17
*/
@Api(value = "医生签名授权表",tags={"医生签名授权表操作接口"})
@RestController
@RequestMapping(value = "/authorize/sign")
public class DrAuthorizeSignController {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrAuthorizeSignController.class);

    @Autowired
    private DrAuthorizeSignService drAuthorizeSignService;

    @ApiOperation(value = "关闭签名授权", notes = "签名管理")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query")})
    @RequestMapping("closeSign")
    public CommonResponse<Boolean> drCloseSign(Long doctorId) throws BusinessException {
        return CommonResponse.success(drAuthorizeSignService.closeAuthorizeSign(doctorId));
    }

    @ApiOperation(value = "开启签名授权", notes = "签名管理")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query")})
    @RequestMapping("/openSign")
    public CommonResponse<Boolean> drOpenSign(Long doctorId) throws BusinessException {
        return CommonResponse.success(drAuthorizeSignService.openAuthorizeSign(doctorId));
    }

    @ApiOperation(value = "是否提醒授权", notes = "签名管理")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query")})
    @GetMapping("ifRemind")
    public CommonResponse<Boolean> ifRemind(Long doctorId) throws BusinessException {
        return CommonResponse.success(drAuthorizeSignService.ifRemind(doctorId));
    }

    @ApiOperation(value = "获取签名状态", notes = "签名管理")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query")})
    @GetMapping("getSignStatus")
    public CommonResponse<Integer> get(Long doctorId) throws BusinessException {
        return CommonResponse.success(drAuthorizeSignService.getAuthorizeSign(doctorId));
    }


}