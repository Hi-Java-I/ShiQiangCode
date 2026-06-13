/**
* 
*/
package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.dto.HospitalListDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IHospitalService;
import com.naiterui.ehp.bs.doctor.vo.HospitalSimpleInfoVO;
import com.naiterui.ehp.bs.doctor.vo.HospitalVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(value = "Hospital", description = "医院相关信息")
@RequestMapping("hospital")
@RestController
public class HospitalController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientGroupController.class);

    @Autowired
    private IHospitalService hospitalService;

    /**
     * 兼容数据库里面存第一执业医院和不存第一执业医院
     *
     * @param request
     * @return
     */
    @ApiOperation(value = "医院列表")
    @PostMapping("/list/page")
    public Result<PageResult<HospitalSimpleInfoVO>> hospitalListPage(@RequestBody HospitalListDTO request) {
        LOGGER.info("医院列表 hospital//list/page  request={}", request);
        PageResult<HospitalSimpleInfoVO> vos = hospitalService.hospitalListPage(request);
        return Result.success(vos);
    }

    /**
     * <根据城市ID获取医院列表>
     * @param cityId
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-21 上午11:10:29 by guoyongxiang
     */
    @ApiOperation(value = "根据城市ID获取医院列表", notes = "获取医院列表", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "cityId", value = "城市ID", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "name", value = "医院名称", required = true, dataType = "string", paramType = "query") })
    @RequestMapping("list")
    @ResponseBody
    public ResponseVO<List<HospitalVO>> getList(Integer cityId, String name) throws BusinessException {
        List<HospitalVO> voList = null;
        if (StringUtils.isEmpty(cityId) && StringUtils.isEmpty(name)) {
            LOGGER.error("城市ID与医院名为空,cityId=" + cityId + ",name=" + name);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        try {
            voList = this.hospitalService.getHopitalList(cityId, name);
        } catch (Exception e) {
            LOGGER.error("获取医院列表异常,cityId=" + cityId);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
        return PublicService.returnResponseVO(voList);
    }

    @GetMapping("getOtherOrg")
    @ResponseBody
    public ResponseVO<HospitalVO> getOtherOrg()  {
        return PublicService.returnResponseVO(hospitalService.getOtherOrg());
    }

}
