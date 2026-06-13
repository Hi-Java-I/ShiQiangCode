package com.drstrong.health.order.third.logistics.shunfeng.service;

import com.drstrong.health.order.model.bo.LogisticsInfoBO;
import com.drstrong.health.order.service.logistics.ILogisticsTraceService;
import com.drstrong.health.order.third.logistics.shunfeng.model.SfTraceParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 顺丰速运
 */
@Slf4j
@Service("shunfeng")
public class SfExpressServiceImpl implements ILogisticsTraceService {

    @Resource
    private SfCommonExpressHandle sfCommonExpressHandle;

    private final String REQUEST_URL = "http://bsp-oisp.sf-express.com/bsp-oisp/sfexpressService";

    private final String CODE = "SQYCYLZX";

    private final String CHECK_WORD = "MP7Fy8vuBVjThSaQ2ZHw4Cfo2ibC2K7a";

    /**
     * 查询物流轨迹，有一些需要通过供应商进行区分，所以需要传入供应商类型
     *
     * @param deliveryId
     * @param phone
     * @param supplierCode
     * @author liuqiuyi
     * @date 2024/3/28 20:10
     */
    @Override
    public LogisticsInfoBO getTrace(String deliveryId, String phone, String supplierCode) {
        return getTrace(deliveryId, phone);
    }

    @Override
    public LogisticsInfoBO getTrace(String deliveryId, String phone) {
        return sfCommonExpressHandle.getTrace(
                SfTraceParam.builder().deliveryId(deliveryId)
                .phone(phone)
                .REQUEST_URL(REQUEST_URL)
                .CODE(CODE)
                .CHECK_WORD(CHECK_WORD)
                .build()
        );
    }
}
