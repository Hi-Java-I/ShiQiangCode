package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IIndexService;
import com.naiterui.ehp.bs.doctor.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@RestController
@Api(value = "医生首页相关接口")
public class IndexController extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(IndexController.class);

    @Autowired
    private IIndexService indexService;

    /**
     * 首页推广码
     */
    @RequestMapping("/spreadCode")
    public String spreadCode(Long doctorId, @RequestParam(value = "refreshFlag",required = false,defaultValue = "0") Integer refreshFlag) throws Exception {
        SpreadVo vo = indexService.findSpreadByDoctorId(doctorId, refreshFlag);
        LOGGER.info("医生id:" + doctorId + "上调用二维码返回值为:" + JacksonMapper.toJson(vo));
        return PublicService.returnValue(ExceptionCodes.SUCCESS, vo);
    }

    /**
     * 首页推广码
     */
    @RequestMapping("/spreadCodeV2")
    public Result<List<SpreadVo>> spreadCodeV2(Long doctorId, @RequestParam(value = "refreshFlag",required = false,defaultValue = "0") Integer refreshFlag) throws Exception {
        SpreadVo vo = indexService.findSpreadByDoctorId(doctorId, refreshFlag);
        LOGGER.info("医生id:" + doctorId + "上调用二维码返回值为:" + JacksonMapper.toJson(vo));
        return Result.success(Collections.singletonList(vo));
    }

    /**
     * 医生APP端首页数据接口(2.0新接口)
     */
    @ApiOperation(value = "医生APP端首页数据接口", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ 
    	@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query") 
    })
    @RequestMapping("index/baseInfo")
    public ResponseVO<BaseInfoVO> baseInfo(@RequestParam Long doctorId) throws Exception {
        LOGGER.info("医生APP端首页数据接口 请求参数：doctorId = [{}]", doctorId);
        BaseInfoVO baseInfoVO = indexService.getIndexBaseInfo(doctorId, UserUtil.getUserId(), UserUtil.getRole());
        return PublicService.returnResponseVO(baseInfoVO);
    }

    @ApiOperation(value = "医生APP端首页数据接口（BD端）", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query")
    })
    @RequestMapping("index/baseInfo/BD")
    public ResponseVO<BaseInfoVO> baseInfoForBd(@RequestParam Long doctorId, @RequestParam Long ucDoctorId, @RequestParam Integer roleId) throws Exception {
        LOGGER.info("医生APP端首页数据接口 请求参数：doctorId = [{}]", doctorId);
        BaseInfoVO baseInfoVO = indexService.getIndexBaseInfo(doctorId, ucDoctorId, roleId);
        return PublicService.returnResponseVO(baseInfoVO);
    }

    /**
     * 医生APP端启动页数据接口(2.17新增)
     */
    @ApiOperation(value = "医生APP端启动页数据接口[2.17新增]", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ 
    	@ApiImplicitParam(name = "doctorId", value = "医生id", required = false, dataType = "long", paramType = "query") 
    })
    @RequestMapping("index/startInfo")
    public ResponseVO<StartInfoVO> startInfo(Long doctorId) throws Exception {
        LOGGER.info("医生APP端启动页数据接口，参数为：doctorId={}", doctorId);
        StartInfoVO startInfoVO = indexService.getStartInfo(doctorId);
        return PublicService.returnResponseVO(startInfoVO);
    }

    @ApiOperation(value = "查询该医生加入的数字营销项目")
    @GetMapping(value = "/index/findDigitalMarketingListByUcDoctorId")
    public Result<List<ProjectInfoVO>> findDigitalMarketingListByUcDoctorId() {
        return Result.success(indexService.findDigitalMarketingListByUcDoctorId());
    }

    @ApiOperation(value = "数字营销应用打开校验")
    @GetMapping(value = "/index/openVerificationDigitalMarketing")
    public Result<OpenVerificationDigitalVO> openVerificationDigitalMarketing(@RequestParam String projectCode) throws IOException {
        return Result.success(indexService.openVerificationDigitalMarketing(projectCode));
    }
}
