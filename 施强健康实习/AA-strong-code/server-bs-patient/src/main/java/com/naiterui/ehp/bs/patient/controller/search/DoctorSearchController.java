package com.naiterui.ehp.bs.patient.controller.search;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import org.slf4j.LoggerFactory;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IDoctorSearchService;
import com.naiterui.ehp.bs.patient.vo.search.ExpertVO;

import io.swagger.annotations.ApiOperation;

/**
 * 捜医生控制器
 * @author fanjiandong
 * @since 1.0.0
 */
@RequestMapping(value = "/search")
@Controller
public class DoctorSearchController {

    private static final Logger LOGGER = LoggerFactory.getLogger(DoctorSearchController.class);

    @Autowired
    private IDoctorSearchService doctorSearchService;

    /**
     * 查找医生
     * @Author fanjiandong
     * @Date 2016年8月2日
     * @since 1.0.0
     * @param keyword
     * @param departId
     * @param cityId
     * @param servingType
     * @param pageVo
     * @return
     */
    @RequestMapping("/list")
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getReserveDoctorList(Long patientId, String keyword, Integer departId, Integer cityId, Integer servingType, PageParamVO pageVo) {
        try {
            LOGGER.info("getDoctorList  parms:" + keyword + ";" + departId + ";" + cityId + ";" + servingType + ";" + pageVo.getPage()
                    + ";" + pageVo.getNum());
            if (cityId == null || departId == null || servingType == null || patientId == null) {
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            servingType = ExpertVO.SERVING_TYPE;
            PageVO<ExpertVO> expertPage = this.doctorSearchService.getReserveDoctorExpertPage(patientId, keyword, departId, cityId, servingType,
                                                                                            pageVo);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, expertPage);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            e.printStackTrace();
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }
}
