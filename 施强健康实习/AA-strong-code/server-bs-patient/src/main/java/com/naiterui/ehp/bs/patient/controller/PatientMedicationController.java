package com.naiterui.ehp.bs.patient.controller;

import org.apache.commons.lang3.StringUtils;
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
import com.naiterui.ehp.bs.patient.service.IPatientMedicationService;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.consult.PatientMedicationVO;
import com.naiterui.ehp.bs.patient.vo.requestparam.PatientBuyMedicineVo;

import io.swagger.annotations.ApiOperation;

/**
 * 患者处方够药咨询管理

 * @version 2016年4月20日 上午11:16:08 by linhf
 */
@RequestMapping("patient/medication")
@Controller
public class PatientMedicationController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientMedicationController.class);

    @Autowired
    private IPatientMedicationService medicationService;

    /**
     * 根据患者id查询患者咨询够药列表
     * @Description
     * @Author linhf
     * @Date 2016年4月21日
     * @since 1.0.0
     * @param param
     * @param pageParamVO
     * @return
     */
    @RequestMapping("list")
    @ResponseBody
    @ApiOperation(value = "据患者id查询患者咨询够药列表", notes = "据患者id查询患者咨询够药列表", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE,
            response = PatientMedicationVO.class)
    public String getBuyMedicationList(PatientBuyMedicineVo param, PageParamVO pageParamVO) {
        LOGGER.info("根据患者id查询患者咨询够药列表 请求参数：param = [{}], pageParamVO = [{}]", param, pageParamVO);
        try {
            // 检验参数
            if (param == null || param.getPatientId() == null || StringUtils.isEmpty(param.getUnionKey())) {
                LOGGER.error("---------- patient buy medicine list ERROR ; illegal param : patientId {},unionKey {}",
                             param == null || param.getPatientId() == null ? "" : param.getPatientId(),
                             param == null || StringUtils.isEmpty(param.getUnionKey()) ? "" : param.getUnionKey());
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }

            // 处理业务为逻辑
            PageVO<PatientMedicationVO> chatPage = this.medicationService.getBuyMedicationList(param, pageParamVO);

            LOGGER.info("---------- patient buy medicine list SUCCESS ;  patientId {},unionKey {}", param.getPatientId(), param.getUnionKey());
            return PublicService.returnValue(ExceptionCodes.SUCCESS, chatPage);
        } catch (BusinessException e) {
            LOGGER.error("根据患者id查询患者咨询够药列表业务异常 请求参数：param = [{}], pageParamVO = [{}] message = [{}]", e.getMessage(),e);
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("根据患者id查询患者咨询够药列表接口异常 请求参数：param = [{}], pageParamVO = [{}]", param, pageParamVO, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }
}
