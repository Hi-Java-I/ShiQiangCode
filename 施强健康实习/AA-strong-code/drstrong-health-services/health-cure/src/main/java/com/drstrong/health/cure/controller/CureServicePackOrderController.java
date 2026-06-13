package com.drstrong.health.cure.controller;

import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.IPUtil;
import com.drstrong.health.cure.service.ICureServicePackOrderService;
import com.drstrong.health.cure.vo.old.UnifiedOrderResultVO;
import com.drstrong.health.cure.vo.servicepack.CureServiceOrderPayInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 服务包购买
 *
 * @author xialiang
 * @Description
 * @date Created in 8:04 2021/9/11
 */
@RestController
@RequestMapping("/cure/service-pack-order")
@Api(tags = "服务包订单")
@Slf4j
public class CureServicePackOrderController {
    @Autowired
    ICureServicePackOrderService cureServicePackOrderService;

    @PostMapping("/pay")
    @ApiOperation(value = "生成服务包订单", httpMethod = "POST")
    public CommonResponse<UnifiedOrderResultVO> pay(@RequestBody CureServiceOrderPayInfoVO cureServiceOrderPayInfoVO,
                                    HttpServletRequest request,
                                    @RequestHeader(value = GlobalConstant.ORIGIN_HEADER) Integer origin,
                                    @RequestHeader(value = GlobalConstant.USER_ID_HEADER) Long ucPatientId) {
        cureServiceOrderPayInfoVO.setIp(IPUtil.getIp(request));
        cureServiceOrderPayInfoVO.setOrigin(origin);
        cureServiceOrderPayInfoVO.setUcPatientId(ucPatientId);
        cureServiceOrderPayInfoVO.setToken(request.getHeader(GlobalConstant.TOKEN_HEADER));
        return cureServicePackOrderService.pay(cureServiceOrderPayInfoVO);
    }

    @GetMapping("/refund")
    public CommonResponse<String> refund(String orderSn, String secretKey){
        //退款
        log.info("收到服务包退款申请  orderSn:{}, secretKey{}", orderSn, secretKey);
        if (!"refundTemp".equals(secretKey)){
            return CommonResponse.success();
        }
        if (StringUtils.isEmpty(orderSn)){
            return CommonResponse.fail("orderSn为空，校验不通过，请检查");
        }
        String refund = cureServicePackOrderService.refund(orderSn);
        return CommonResponse.success(refund);
    }
}
