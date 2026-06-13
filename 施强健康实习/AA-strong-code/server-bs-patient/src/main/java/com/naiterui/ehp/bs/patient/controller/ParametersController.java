package com.naiterui.ehp.bs.patient.controller;

import java.util.List;


import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IHospitalService;
import com.naiterui.ehp.bs.patient.service.IParametersService;
import com.naiterui.ehp.bs.patient.utils.cache.BaseParamCacheUtil;
import com.naiterui.ehp.bs.patient.vo.CacheDataVO;
import com.naiterui.ehp.bs.patient.vo.common.HospitalVO;
import com.naiterui.ehp.bs.patient.vo.parameters.ParametersVO;

import io.swagger.annotations.ApiOperation;

/**
 * 系统常用参数业务控制器
 * @Description 提供系统一下参数类信息的获取

 * @version 2015年6月24日 上午10:44:58 by Amber
 */
@RequestMapping("patient")
@Controller
public class ParametersController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ParametersController.class);

    @Autowired
    private IParametersService parametersService;

    @Autowired
    private IHospitalService hospitalService;

    @ResponseBody
    @RequestMapping("refresh")
    public ResponseVO<Void> refreshParams() throws BusinessException{
    	parametersService.refreshParameters();
    	return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
    
    @ResponseBody
    @RequestMapping("params")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getParameters() {
        ParametersVO parametersVo = null;
        try {
            parametersVo = this.parametersService.getParameters();
            LOGGER.info("---------- params SUCCESS ;");
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode(), parametersVo);
        } catch (Exception e) {
            LOGGER.error("---------- params ERROR ;", e);
            return PublicService.returnValue(ExceptionCodes.FAILED, parametersVo);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS, parametersVo);
    }

    @ResponseBody
    @RequestMapping("cacheData")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getCacheData(Long cityVers, Long depVers) {
        CacheDataVO data = new CacheDataVO();
        try {
            data = this.parametersService.getCacheData(cityVers, depVers);
            LOGGER.info("---------- params SUCCESS ;");
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode(), data);
        } catch (Exception e) {
            LOGGER.error("---------- params ERROR ;", e);
            return PublicService.returnValue(ExceptionCodes.FAILED, data);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS, data);
    }

    @ResponseBody
    @RequestMapping("nextCity")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getNextVersionCity() {
        try {
            BaseParamCacheUtil.getCacheCityNextVersion();
        } catch (Exception e) {
            LOGGER.error("---------- params ERROR ;", e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    /**
     * 按城市或名字获取医院列表 ParametersController.getHospitals()<BR>
     * <P>
     * Author : Amber
     * </P>
     * <P>
     * Date : 2015年9月11日
     * </P>
     * @param cityId 城市id
     * @param name 城市名
     * @return
     * @throws Exception
     */
    @ResponseBody
    @RequestMapping("hospitals")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getHospitals(Integer cityId, String name) {
        LOGGER.info("---------- hospitals SUCCESS ; cityId {},name {}", cityId, name);
        List<HospitalVO> hospitals = this.hospitalService.getHospitalList(cityId, name);
        return PublicService.returnValue(ExceptionCodes.SUCCESS, hospitals);

    }

    /**
     * <搜索医院>
     * <详细描述>
     * @param keyword 关键字
     * @return
     * @throws Exception String <返回值描述>
     * @Throws 异常信息
     * @History 2015年10月19日 下午8:53:24 by Amber
     */
    @ResponseBody
    @RequestMapping("hospital/search")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String searchHospitals(String keyword) {
        try {
            // 查询
            String result = this.hospitalService.searchHospitals(keyword);
            LOGGER.info("---------- search hospital success keyword is {}", keyword);
            return result;
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("--------- search hospital error keyword is {}", keyword, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }
}
