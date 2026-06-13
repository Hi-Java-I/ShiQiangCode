package com.naiterui.ehp.bs.patient.controller.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;

import io.swagger.annotations.ApiOperation;

@Controller
@RequestMapping("task/reservation")
public class ReservationTaskController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReservationTaskController.class);

    /**
     * 15分钟未支付取消订单
     * ReservationTaskController.reservationDetail()
     * @Author YongYang
     * @Date 2016年7月28日
     * @since 1.0.0
     * @param orderSn
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/noPayOrder")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String noPayOrders(String orderSn) {
        /*try {
            LOGGER.info("-----------Reservat-----------ReservationTaskController Method NonPayOrder OrderSn：{}ionTaskController Method NonPayOrder OrderSn：{}", orderSn);
            this.patientReservationService.updateNoPayStatus(orderSn);
            return PublicService.returnValue(ExceptionCodes.SUCCESS);
        } catch (BusinessException b) {
            LOGGER.info("-----------ReservationTaskController Method NonPayOrder OrderSn：{}", orderSn);
            return PublicService.returnValue(b.getCode());
        } catch (Exception e) {
            LOGGER.info("-----------ReservationTaskController Method NonPayOrder OrderSn：{}", orderSn, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }*/
        return null;
    }
}
