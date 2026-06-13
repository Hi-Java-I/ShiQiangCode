package com.naiterui.ehp.bs.patient.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.domain.PayInfo;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IPayInfoService;

import io.swagger.annotations.ApiOperation;

/**
 * 支付控制类,主要用于生成支付订单,查询支付订单,订单支付成功后回调
 * @author chenlin
 * @since 1.0.0
 */
@RequestMapping("pay")
@Controller
public class PayInfoController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PayInfoController.class);

    @Autowired
    private IPayInfoService payInfoService;

    /**
     * 根据订单号修改订单状态（订单改为失败状态）
     * PayInfoController.updatePayInfoStatusByOrderNo()
     * @Author xuchong
     * @Date 2016年8月3日
     * @since 1.0.0
     * @param orderNo
     * @return
     */
    @ResponseBody
    @RequestMapping("updateByOrderNo")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String updatePayInfoStatusByOrderNo(String orderNo) {
        try {
            LOGGER.info("request param is orderNo {}", orderNo);
            this.payInfoService.updateOrderStatusByOrderNo(orderNo, PayInfo.PAY_STATUS_FAIL);
            return PublicService.returnValue(ExceptionCodes.SUCCESS);
        } catch (Exception e) {
            LOGGER.error("order update failed,orderNo is {}", orderNo, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

}
