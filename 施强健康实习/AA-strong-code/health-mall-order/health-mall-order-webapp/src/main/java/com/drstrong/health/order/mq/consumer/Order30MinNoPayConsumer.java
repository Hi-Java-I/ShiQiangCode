package com.drstrong.health.order.mq.consumer;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.entity.OrderCombineDO;
import com.drstrong.health.order.mq.model.event.Order30MinNoPayEvent;
import com.drstrong.health.order.remote.old.IPatientFeignClient;
import com.drstrong.health.order.service.IOrderCombineService;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * </p>
 *
 * @author xialiang
 * @since Created in 11:42 2022/1/5
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.30.min.no.pay.topic}",
        consumerGroup = "${order.30.min.no.pay.consumer.group}")
public class Order30MinNoPayConsumer implements RocketMQListener<Order30MinNoPayEvent> {

    @Autowired
    IPatientFeignClient patientFeignClient;

    @Resource
    private IOrderCombineService orderCombineService;
    @Autowired
    UcUserFacade ucUserFacade;

    @Override
    public void onMessage(Order30MinNoPayEvent order30MinNoPayEvent) {
        String orderSn = order30MinNoPayEvent.getOrderSn();
        if(StringUtils.isBlank(orderSn)){
            log.info("Order30MinNoPayConsumer onMessage orderSn is blank");
            return;
        }
        OrderCombineDO orderCombine = orderCombineService.findByOrderSn(orderSn);
        if (!Objects.equals(OrderStatusEnum.WAIT_PAYMENT.getCode(), orderCombine.getOrderStatus())) {
            //不是待支付不用发送消息
            return;
        }
        List<SimplePatientVO> data = ucUserFacade.ucId2Patient(orderCombine.getUserId()).getData();
        if (data == null) {
            log.error("根据用户中心id获取到的用户id为null");
            return;
        }
        Long patientId = 0L;
        if (data.size() > 1) {
            for (SimplePatientVO vo : data) {
                if (vo.getAgencyId() == 2) {
                    patientId = vo.getPatientId();
                    break;
                }
            }
        } else {
            SimplePatientVO patientVO = data.get(0);
            patientId = patientVO.getPatientId();
        }
        Map<String, Object> paramMap = new HashMap<>(16);
        paramMap.put("id", orderCombine.getId());
        paramMap.put("orderSn", orderSn);
        paramMap.put("patientId", patientId);
        try {
            patientFeignClient.patientPush(IPatientFeignClient.PATIENT_PUSH_PLATFORMID, IPatientFeignClient.ORDER_NO_BUY,
                    JSON.toJSONString(paramMap));
            log.info("发送订单未购提醒,参数:{}", JSON.toJSONString(paramMap));
        } catch (Exception e) {
            log.error("订单半小时未购提醒推送异常!", e);
        }
    }
}
