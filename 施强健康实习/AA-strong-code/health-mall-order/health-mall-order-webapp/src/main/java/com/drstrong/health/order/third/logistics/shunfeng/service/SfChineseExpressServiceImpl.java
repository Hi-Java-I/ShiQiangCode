package com.drstrong.health.order.third.logistics.shunfeng.service;

import com.drstrong.health.order.model.bo.LogisticsInfoBO;
import com.drstrong.health.order.service.logistics.ILogisticsTraceService;
import com.drstrong.health.order.third.logistics.shunfeng.model.SfTraceParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 中药顺丰速运
 */
@Slf4j
@Service("chineseMedicineShunfeng")
public class SfChineseExpressServiceImpl implements ILogisticsTraceService {

    @Resource
    private SfCommonExpressHandle sfCommonExpressHandle;

    private final String REQUEST_URL = "http://bsp-ois.sf-express.com/bsp-ois/sfexpressService";

    private final String CODE = "5103353082";

    private final String CHECK_WORD = "NpR3l7j7KB9F2bGIvS4CdGzb0ROsG6As";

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
                        .phone(null)
                        .REQUEST_URL(REQUEST_URL)
                        .CODE(CODE)
                        .CHECK_WORD(CHECK_WORD)
                        .build()
        );
    }
}
