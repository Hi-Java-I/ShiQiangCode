package com.naiterui.ehp.bs.recommend.controller.openapi;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.ancun.netsign.utils.RSAUtils;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.recommend.service.IESignAcSignService;
import com.naiterui.ehp.bs.recommend.vo.AcsignNotfiyResultParamVO;

/**
 * @author guoyongxiang
 * @date 2019-07-23 14:43
 * @since 1.0.0
 */
@RequestMapping("openapi/acsgin")
@RestController
public class OpenAcsignController {

    private static final Logger LOGGER = LoggerFactory.getLogger(OpenAcsignController.class);
    private static final String PUBLIC_KEY = ConfigUtil.getString("esign.verifysign.publickey.acsign");
    @Autowired
    private IESignAcSignService eSignAcSignService;

    /**
     * 爱签签署结果回调通知
     * e.g. : {"action":"signCompleted","contractNo":"c123","status":"2","signTime":"2019-10-15 12:10:05","timestamp":12345678912,
     * "validityTime":"2019-10-19 12:10:05"}
     *
     * @param contractNo
     * @param status
     * @param timestamp
     */

    @RequestMapping("sign/result")
    public String signResult(AcsignNotfiyResultParamVO paramVO, String sign) throws BusinessException {
        LOGGER.info("电子签名-签署结果通知 body:{}, sign:{}", paramVO, sign);
        // 验签
        String sortJsonStr = JSONObject.toJSONString(paramVO, SerializerFeature.MapSortField);
        boolean pass = RSAUtils.rsaSignCheck(sign, sortJsonStr, PUBLIC_KEY);
        if (pass) {
            eSignAcSignService.signResult(paramVO.getContractNo(), Integer.valueOf(paramVO.getStatus()), paramVO.getSignTime());
            return "ok";
        }
        return "sign err";
    }
}
