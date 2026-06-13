package com.drstrong.health.order.utils;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.order.dao.mysql.LogisticsCompanyDO;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.remote.old.IPatientFeignClient;
import com.drstrong.health.order.service.ILogisticsCompanyService;
import com.drstrong.health.order.service.ILogisticsOrderService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/8/18
 */
@Slf4j
@Component
public class PushMessageUtil {

    @Autowired
    private ILogisticsOrderService logisticsOrderService;

    @Autowired
    private IOrderService orderService;

    @Autowired
    private IPatientFeignClient patientFeignClient;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private ILogisticsCompanyService logisticsCompanyService;

    /**
     * 发送发货成功消息到患者端
     */
    public void pushMsgToUser(String orderSn) {
        LogisticsOrderDO logisticsOrder = logisticsOrderService.getLogisticsOrderByOrderSn(orderSn);
        try {
            OrderDO byOrderSn = orderService.findByOrderSn(orderSn);
            LogisticsCompanyDO logisticsCompany = logisticsCompanyService.getLogisticsCompanyById(logisticsOrder.getLogisticsCompanyId());
            List<SimplePatientVO> data = ucUserFacade.ucId2Patient(byOrderSn.getUserId()).getData();
            if (data == null) {
                log.error("根据用户中心id获取到的用户id为null");
                return;
            }
            String name = null;
            Long patientId = 0L;
            if (data.size() > 1) {
                for (SimplePatientVO vo : data) {
                    if (vo.getAgencyId() == 2) {
                        patientId = vo.getPatientId();
                        name = vo.getPatientName() != null ? vo.getPatientName() : vo.getPatientNickName();
                        break;
                    }
                }
            } else {
                SimplePatientVO patientVO = data.get(0);
                patientId = patientVO.getPatientId();
                name = patientVO.getPatientName() != null ? patientVO.getPatientName() : patientVO.getPatientNickName();
            }
            // 物流公司名称
            String logisticsCompanyName = logisticsCompany.getName();

            Map<String, Object> paramMap = new HashMap<>(16);
            paramMap.put("id", logisticsOrder.getOrderId());
            paramMap.put("orderSn", logisticsOrder.getOrderSn());
            paramMap.put("patientId", patientId);
            //物流单号
            paramMap.put("deliveryId", logisticsOrder.getDeliveryId());
            paramMap.put("userName", name != null ? name : "患者");
            paramMap.put("logisticseCompany", logisticsCompanyName);

            patientFeignClient.patientPush(IPatientFeignClient.PATIENT_PUSH_PLATFORMID, IPatientFeignClient.ORDER_DELIVERY,
                    JSON.toJSONString(paramMap));
            log.info("发送发货消息成功，订单信息{}", logisticsOrder);
        } catch (Exception e) {
            log.error("发送发货消息失败，订单信息{}", logisticsOrder, e);
        }
    }
}
