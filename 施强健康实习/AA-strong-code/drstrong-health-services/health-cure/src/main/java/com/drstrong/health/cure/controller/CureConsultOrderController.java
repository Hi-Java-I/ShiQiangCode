package com.drstrong.health.cure.controller;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.bo.old.UnifiedOrderResultBO;
import com.drstrong.health.cure.dto.CureConsultOrderDTO;
import com.drstrong.health.cure.entity.CureConsultOrder;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.mapper.CureConsultOrderMapper;
import com.drstrong.health.cure.mapper.CureReserveOrderMapper;
import com.drstrong.health.cure.service.ICureConsultOrderService;
import com.drstrong.health.cure.service.reserve.impl.ReverseOfflineRegisterMessageServiceImpl;
import com.drstrong.health.cure.vo.consult.ConsultOrderShareVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * <p>
 * 问诊订单 前端控制器
 * </p>
 *
 * @author lixing
 * @since 2021-09-05
 */
@RestController
@RequestMapping("/cure/consult-order")
@Api(tags = "问诊订单")
public class CureConsultOrderController {

    @Autowired
    ICureConsultOrderService iCureConsultOrderService;

    /**
     * 生成问诊订单并支付
     *
     * @param cureConsultOrderDTO
     * @return
     */
    @PostMapping("/create-and-pay")
    @ApiOperation(value = "生成问诊订单并支付", httpMethod = "POST")
    public CommonResponse<UnifiedOrderResultBO> createConsultOrderAndPay(@RequestBody CureConsultOrderDTO cureConsultOrderDTO, HttpServletRequest request) {
        return iCureConsultOrderService.createConsultOrderAndPay(cureConsultOrderDTO, request);
    }

    /**
     * 分享问诊订单查看
     */
    @PostMapping("create-and-share")
    @ApiOperation(value = "生成问诊订单并分享", httpMethod = "POST")
    public CommonResponse<ConsultOrderShareVO> createConsultOrderAndShare(@RequestBody CureConsultOrderDTO cureConsultOrderDTO){
        return iCureConsultOrderService.createConsultOrderAndShare(cureConsultOrderDTO);
    }
    /**
     * 在分享的问诊订单处支付
     *
     * @param cureConsultOrderDTO
     * @return
     */
    @PostMapping("/pay")
    @ApiOperation(value = "支付问诊订单", httpMethod = "POST")
    public CommonResponse<Object> pay(@RequestBody CureConsultOrderDTO cureConsultOrderDTO, HttpServletRequest request) {
        return iCureConsultOrderService.pay(cureConsultOrderDTO, request);
    }

}
