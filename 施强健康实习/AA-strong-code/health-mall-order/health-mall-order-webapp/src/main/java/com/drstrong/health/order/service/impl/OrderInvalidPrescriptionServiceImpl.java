package com.drstrong.health.order.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.OperateConstant;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.im.RecommendInvalidMessage;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.order.config.OrderConfig;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.entity.OrderCombineDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderPrescriptionDO;
import com.drstrong.health.order.mq.model.prescription.PrescriptionInvalidMqMsg;
import com.drstrong.health.order.remote.outer.plus.PostSaleManagePlusService;
import com.drstrong.health.order.service.IOrderCombineService;
import com.drstrong.health.order.service.IOrderInvalidPrescriptionService;
import com.drstrong.health.order.service.IOrderPrescriptionService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.postsale.constants.StartPostsaleReasonEnum;
import com.drstrong.health.postsale.model.request.DirectAddRequest;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Author zkp
 * @Date 2022/9/6 15:21
 **/
@Slf4j
@Service
public class OrderInvalidPrescriptionServiceImpl implements IOrderInvalidPrescriptionService {


    @Resource
    private IOrderPrescriptionService orderPrescriptionService;

    @Resource
    private IOrderCombineService orderCombineService;

    @Resource
    private PostSaleManagePlusService postSaleManagePlusService;

    @Resource
    private IOrderService orderService;

    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private OrderConfig orderConfig;

    /**
     * 处方废弃
     * 目前中西药处方\健康辅助方都可以作废
     *
     * @param message
     */
    @Override
    public void invalidPrescription(PrescriptionInvalidMqMsg message) {
        if (null == message || null == message.getType() || null == message.getRecommendInvalidMessage()) {
            log.error("InvalidPrescriptionConsumer consumer message is null,message :{}", JSONUtil.toJsonStr(message));
            return;
        }
        // 获取虚拟父订单
        List<OrderCombineDO> orderCombineList = getOrderCombineList(message);
        if(CollectionUtils.isEmpty(orderCombineList)){
            sendImMessage(message, Boolean.FALSE);
            log.info("InvalidPrescriptionConsumer consumer order no buy, message:{}", message);
            return;
        }

        //根据购买状态发送不同 IM 消息
        sendImMessage(message, OrderStatusEnum.WAIT_DELIVER.getCode().equals(orderCombineList.get(0).getOrderStatus()));
        orderCombineList.forEach(orderCombineDO -> {
            if (OrderStatusEnum.CANCELED.getCode().equals(orderCombineDO.getOrderStatus())) {
                log.info("虚拟父订单状态为已经取消，不处理处方作废的请求，虚拟父订单为：{}", orderCombineDO.getOrderSn());
                return;
            }
            //已支付
            if (OrderStatusEnum.WAIT_DELIVER.getCode().equals(orderCombineDO.getOrderStatus())) {
                if (StringUtils.isNotBlank(orderCombineDO.getMallOrderSn())){
                    List<OrderDO> orderDOS = orderService.findSubOrdersByParentOrderSn(orderCombineDO.getMallOrderSn());
                    Optional.ofNullable(orderDOS).orElse(new ArrayList<>()).forEach(orderDO -> {
                        DirectAddRequest request = new DirectAddRequest();
                        request.setOrderSn(orderDO.getOrderSn());
                        request.setStartReason(StartPostsaleReasonEnum.PRESCRIPTION_CHANGE.code);
                        request.setRemark("");
                        request.setUserId(message.getUcDoctorId());
                        request.setHandleUserName(String.valueOf(message.getUcDoctorId()));
                        request.setOperateType(OperateConstant.OPERATE_TYPE_USER);
                        postSaleManagePlusService.directAdd(request);
                    });
                }
            }
            //未支付
            if (OrderStatusEnum.WAIT_PAYMENT.getCode().equals(orderCombineDO.getOrderStatus())) {
                orderCombineService.combineAutoCancel(orderCombineDO.getOrderSn(), message.getUcDoctorId());
            }
        });
    }

    /**
     * 获取虚拟父订单列表
     *
     * @author liuqiuyi
     * @date 2023/11/16 13:54
     */
    private List<OrderCombineDO> getOrderCombineList(PrescriptionInvalidMqMsg message) {
        return mallGetOrderCombines(message);
    }

    /**
     * 商城获取虚拟父订单的列表
     * @param message
     * @return
     */
    private List<OrderCombineDO> mallGetOrderCombines(PrescriptionInvalidMqMsg message) {
        if(null == message.getPrescriptionId()){
            return Lists.newArrayList();
        }
        ArrayList<Integer> businessTypes = Lists.newArrayList(message.getType());
        List<OrderPrescriptionDO> orderPrescriptionList = orderPrescriptionService.findByBusinessIdAndUserIdAndTypes(message.getPrescriptionId(), message.getUcPatientId(), businessTypes);
        if (CollectionUtils.isEmpty(orderPrescriptionList)) {
            log.info("未查询到作废处方对应的订单信息:prescriptionId:{},userId:{}", message.getPrescriptionId(), message.getUcPatientId());
            return Lists.newArrayList();
        }
        //设置处方状态为作废
        orderPrescriptionList.forEach(orderPrescriptionDO -> {
            orderPrescriptionDO.setInvalid(true);
        });
        orderPrescriptionService.updateBatchById(orderPrescriptionList);
        //根据父订单进行分组
        Map<String, List<OrderPrescriptionDO>> mallParentOrderSnAndPrescriptionsMap = orderPrescriptionList.stream().collect(Collectors.groupingBy(OrderPrescriptionDO::getOrderParentSn));
        //查找这批父订单对应的combineOrderSn
        return orderCombineService.findByMallOrderSns(mallParentOrderSnAndPrescriptionsMap.keySet());
    }

    /**
     * 处方作废发送 IM 消息
     * @param message
     * @param buy
     */
    private void sendImMessage(PrescriptionInvalidMqMsg message, Boolean buy) {
        RecommendInvalidMessage recommendInvalidMessage = message.getRecommendInvalidMessage();
        // 健康用品文案
        String formatContent = "";
        if (ObjectUtil.equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue(), message.getType())) {
            formatContent = String.format(orderConfig.getInvalidHealthPrescriptionContent(), recommendInvalidMessage.getDoctorName());
        } else {
            // 其余类型的文案一样
            formatContent = String.format(orderConfig.getNewInvalidPrescriptionContent(), recommendInvalidMessage.getDoctorName());
        }
        recommendInvalidMessage.setContent(formatContent);
        //im处方作废消息
        CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO = new CustomMessagePatientDoctorDTO() {
            {
                setPatientId(message.getUcPatientId());
                setFrom(String.valueOf(message.getUcDoctorId()));
                setFromType(UserTypeEnum.DOCTOR);
                setDoctorId(message.getUcDoctorId());
                setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
                setMsgType(MsgTypeEnum.RECOMMEND_INVALID.getBusinessType());
                String jsonStr = JSONObject.toJSONString(recommendInvalidMessage);
                Map paramMap = JSONObject.parseObject(jsonStr);
                setData(paramMap);
            }
        };
        log.info("调用im发送处方作废消息：from:{}, ucPatientId:{}", customMessagePatientDoctorDTO.getFrom(), customMessagePatientDoctorDTO.getPatientId());
        try {
            imServiceApi.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);
        } catch (Exception e) {
            log.info("调用im发送处方作废消息异常", e);
        }
    }

}
