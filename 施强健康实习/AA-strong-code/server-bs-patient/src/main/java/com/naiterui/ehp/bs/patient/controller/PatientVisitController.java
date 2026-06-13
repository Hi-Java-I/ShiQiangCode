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
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IPatientVisitService;
import com.naiterui.ehp.bs.patient.vo.visit.DrVisitRecomVO;
import com.naiterui.ehp.bs.patient.vo.visit.PatientVisitRecordVO;

import io.swagger.annotations.ApiOperation;

/**
 * 用药随访

 */
@RequestMapping("visit")
@Controller
public class PatientVisitController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientVisitController.class);

    @Autowired
    private IPatientVisitService patientVisitService;

    /**
     * 获取随访记录信息
     * @param visitId
     * @return
     * @History 2016年11月11日 下午2:28:42 by wangchuan
     */
    @RequestMapping("details")
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getVisitRecordDetails(Long visitId, Long patientId) {
        LOGGER.info("获取随访记录详情，参数：patientId:{};visitId:{}", patientId, visitId);
        if (patientId == null || visitId == null) {
            LOGGER.info("参数为空");
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }
        PatientVisitRecordVO visitRecord = null;
        try {
            visitRecord = this.patientVisitService.getVisitDetailsById(patientId, visitId);
        } catch (BusinessException e1) {
            LOGGER.error("获取随访记录详情业务异常",e1);
            return PublicService.returnValue(e1.getCode());
        } catch (Exception e) {
            LOGGER.error("获取随访记录详情异常", e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS, visitRecord);
    }

    /**
     * 填写随访
     * @return
     * @History 2016年11月11日 下午2:32:46 by wangchuan
     */
    @RequestMapping("send")
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String sendVisit(Long patientId, Long visitId, String visitInfo) {
        LOGGER.info("患者提交随访记录，参数：patientId:{};visitId:{};visitInfo:{}", patientId, visitId, visitInfo);
        if (patientId == null || visitId == null || StringUtils.isBlank(visitInfo)) {
            LOGGER.error("患者提交随访记录，参数错误");
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }

        try {
            // 1. 保存随访信息
            this.patientVisitService.saveVisitInfo(visitId, visitInfo, patientId);

            return PublicService.returnValue(ExceptionCodes.SUCCESS);
        } catch (BusinessException e1) {
            LOGGER.error("患者提交随访记录，业务异常",e1);
            return PublicService.returnValue(e1.getCode());
        } catch (Exception e) {
            LOGGER.error("患者提交随访记录异常", e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

    }

    /**
     * 商品详情
     * @param orderId
     * @return
     * @History 2016年11月16日 上午10:34:20 by wangchuan
     */
    @RequestMapping("goodsDetails")
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    // 入口已屏蔽，H5端仍在调用
    @Deprecated
    public String getVisitGoodsDetailsInOrder(Long patientId, Long orderId) {
        LOGGER.info("获取订单中商品详情，参数：patientId:{};orderId:{}", patientId, orderId);
        if (patientId == null || orderId == null) {
            LOGGER.error("参数为空");
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }
        DrVisitRecomVO goodsDetails = null;
        try {
            goodsDetails = this.patientVisitService.getVisitPrescriptionDetails(orderId, patientId);
        } catch (BusinessException e1) {
            LOGGER.error("获取订单中商品详情，业务异常",e1);
            return PublicService.returnValue(e1.getCode());
        } catch (Exception e) {
            LOGGER.error("获取订单中商品详情异常", e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS, goodsDetails);
    }
}
