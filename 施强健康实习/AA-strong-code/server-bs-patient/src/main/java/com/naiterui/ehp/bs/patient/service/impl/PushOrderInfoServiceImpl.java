package com.naiterui.ehp.bs.patient.service.impl;

import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bs.patient.prodocl.crm.SynBaseInfo;
import com.naiterui.ehp.bs.patient.service.IPushOrderInfoService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;

/**
 * 异步推订单信息给CRM
 * @author YongYang
 * @since 1.0.0
 */
@Service
public class PushOrderInfoServiceImpl implements IPushOrderInfoService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AsynchronousServiceImpl.class);

    private static final String SYN_CRM_ORDER_URL = ConfigKeyUtil.getString(PatientConstant.SYN_CRM_ORDER_URL);

    /**
     * 推送订单信息
     * AsyPushOrderInfoService.pushOrderInfo()
     * @Author YongYang
     * @Date 2016年7月27日
     * @since 1.0.0
     */
    @Override
    public void pushOrderInfo(SynBaseInfo synBaseInfo) {
        try {
            LOGGER.info("------------ Syn Crm Order Start");
            LOGGER.info("------------ Syn Crm Url：{}", SYN_CRM_ORDER_URL);
            String params = JacksonMapper.toJson(synBaseInfo);
            LOGGER.info("【上行报文】：{}", params);
            RpcHttpUtils.asyncCallPost(SYN_CRM_ORDER_URL, params, synBaseInfo.getOrderid(), synBaseInfo.getTimestamp().getTime());
            LOGGER.info("------------ Syn Crm Order End");
        } catch (Exception e) {
            LOGGER.error("------------ Syn Crm Exp OrderId:{}", synBaseInfo.getOrderid(), e);
        }

    }
}
