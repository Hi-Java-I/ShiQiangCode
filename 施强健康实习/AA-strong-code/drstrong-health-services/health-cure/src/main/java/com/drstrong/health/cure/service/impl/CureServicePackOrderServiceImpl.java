package com.drstrong.health.cure.service.impl;

import com.drstrong.health.common.constant.AgencyIdConstant;
import com.drstrong.health.common.constant.SessionConstants;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MqDelayLevelEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ServicePackMqMsg;
import com.drstrong.health.cure.bo.old.*;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.constants.old.BusiConstant;
import com.drstrong.health.cure.entity.servicepack.CureServiceBought;
import com.drstrong.health.cure.entity.servicepack.CureServicePack;
import com.drstrong.health.cure.entity.servicepack.CureServicePackOrder;
import com.drstrong.health.cure.feign.NewPayFeign;
import com.drstrong.health.cure.feign.PayFeign;
import com.drstrong.health.cure.mapper.CureServicePackMapper;
import com.drstrong.health.cure.service.ICureServicePackOrderService;
import com.drstrong.health.cure.service.handler.MqMessageHandler;
import com.drstrong.health.cure.util.PayUtil;
import com.drstrong.health.cure.util.ScheduleUtils;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.drstrong.health.cure.vo.old.UnifiedOrderResultVO;
import com.drstrong.health.cure.vo.servicepack.CureServiceOrderPayInfoVO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.uaa.api.SessionFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserVO;
import com.drstrong.health.user.vo.doctor.SimpleDoctorVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author xialiang
 * @Description
 * @date Created in 8:06 2021/9/11
 */
@Service
@Slf4j
public class CureServicePackOrderServiceImpl implements ICureServicePackOrderService {
    @Autowired
    PayFeign payFeign;
    @Autowired
    NewPayFeign newPayFeign;
    @Autowired
    UcUserFacade ucUserFacade;
    @Autowired
    CureServicePackMapper cureServicePackMapper;
    @Autowired
    MqMessageHandler mqMessageHandler;
    @Autowired
    ScheduleUtils scheduleUtils;
    @Autowired
    ImServiceApi imServiceApi;
    @Autowired
    SessionFacade sessionFacade;
    @Value(value = "${health.cure.rocketmq.topic.service-pack-24h-no-paid-delay-msg}")
    private String thirtyMinutePatientNoPaidTopic;
    @Value(value = "${health.cure.rocketmq.topic.service-pack-30days-reset-delay-msg}")
    private String thirtyDaysUpdateTimesLeftTopic;
    @Value(("${ehp.domain.pay}"))
    String cureUrl;
    @Value("${schedule-url.svc-pack-expired}")
    String svcPackExpiredUrl;
    @Value("${schedule-url.reset-coupon-of-pack}")
    String resetCouponOfPackUrl;
    @Value("${useNingBoPay}")
    Boolean useNewPay;
    public final SimpleDateFormat df = new SimpleDateFormat(BusinessConstant.DATE_TIME_FORMAT);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<UnifiedOrderResultVO> pay(CureServiceOrderPayInfoVO cureServiceOrderPayInfoVO) throws BusinessException{
        log.info("into service pack order pay function, params:{}", cureServiceOrderPayInfoVO);
        //查询是否存在未过期的服务包
        Integer numOfServiceBought = cureServicePackMapper.getNumOfServiceBoughtNoExpired(cureServiceOrderPayInfoVO.getPackId(), cureServiceOrderPayInfoVO.getUcPatientId());
        if (numOfServiceBought != null && numOfServiceBought > 0){
            return CommonResponse.fail("已购买该服务包，请勿重复购买");
        }
        Long ucPatientId = cureServiceOrderPayInfoVO.getUcPatientId();
        Integer origin = cureServiceOrderPayInfoVO.getOrigin();
        Result<BusinessUserVO> businessUserVOResult = ucUserFacade.ucId2User(UcUserIdDTO.builder()
                .ucDoctorId(cureServiceOrderPayInfoVO.getUcDoctorId())
                .ucPatientId(ucPatientId)
                .build());
        log.info("get doctor/patient msg success:{}", businessUserVOResult);
        if (!businessUserVOResult.isSuccess()) {
            throw new BusinessException("获取医生、患者信息失败");
        }
        SimpleDoctorVO doctorVO = businessUserVOResult.getData().getDoctorVO();
        List<SimplePatientVO> patientVOS = businessUserVOResult.getData().getPatientVOS();
        if (Objects.isNull(doctorVO)){
            throw new BusinessException("获取医生信息失败");
        }
        if (CollectionUtils.isEmpty(patientVOS)) {
            throw new BusinessException("获取患者信息失败");
        }

        Result<String> openIdData = sessionFacade.getSessionValue(AccountTypeEnum.PATIENT.getValue(),
        SessionConstants.CURRENT_OPEN_ID,
        cureServiceOrderPayInfoVO.getToken());

        log.info("get openId from uaa success, openId:{}", openIdData);
        if (!openIdData.isSuccess()) {
            throw new BusinessException("获取患者openId失败");
        }
        String openId = openIdData.getData();
        SimplePatientVO patientVO = patientVOS.get(0);
        if (patientVOS.size() > 1 && patientVO.getAgencyId() == AgencyIdConstant.HAINAN_AGENCY) {
            patientVO = patientVOS.get(1);
        }
        CureServicePackOrder orderByUserAndPack = cureServicePackMapper.getOrderByUserAndPack(cureServiceOrderPayInfoVO.getPackId(), ucPatientId);
        String tmpPatientName = StringUtils.isEmpty(patientVO.getPatientNickName())?"":patientVO.getPatientNickName();
        String patientName = StringUtils.isEmpty(patientVO.getPatientName())?tmpPatientName:patientVO.getPatientName();
        log.info("get order from db order = {}", orderByUserAndPack);
        if (orderByUserAndPack == null) {
            ResponseVO<Map<String, String>> orderSnResponseVO = payFeign.getOrderSn(2);
            log.info("generate orderSn remote success :{}", orderSnResponseVO);
            if (orderSnResponseVO == null || orderSnResponseVO.getCode() != 0) {
                throw new BusinessException("生成订单号失败");
            }
            CureServicePack priceOfServicePack = cureServicePackMapper.getPriceOfServicePack(cureServiceOrderPayInfoVO.getPackId());
            if (cureServiceOrderPayInfoVO.getPrice() != null &&
                    !Objects.equals(cureServiceOrderPayInfoVO.getPrice(), priceOfServicePack.getPrice())){
                return CommonResponse.fail("传入的价格与服务包实际价格不一致!");
            }
            orderByUserAndPack = CureServicePackOrder.builder()
                    .orderSn(orderSnResponseVO.getData().get(0).get("orderSn"))
                    .doctorId(doctorVO.getId())
                    .doctorName(doctorVO.getName())
                    .ucDoctorId(cureServiceOrderPayInfoVO.getUcDoctorId())
                    .patientId(patientVO.getPatientId())
                    .patientName(patientName)
                    .ucPatientId(ucPatientId)
                    .createdBy(ucPatientId)
                    .payStatus(CureServicePackOrder.PAY_STATUS_TO_BE_PAID)
                    .orderStatus(CureServicePackOrder.ORDER_STATUS_TO_BE_PAID)
                    .createdAt(new Date(System.currentTimeMillis()))
                    .packId(cureServiceOrderPayInfoVO.getPackId())
                    .price(priceOfServicePack.getPrice())
                    .build();
            cureServicePackMapper.saveServicePackOrder(orderByUserAndPack);
            ServicePackMqMsg servicePackMqMsg = new ServicePackMqMsg();
            servicePackMqMsg.setPackId(cureServiceOrderPayInfoVO.getPackId());
            servicePackMqMsg.setUcPatientId(ucPatientId);
            // 30 分钟订单失效
            mqMessageHandler.sendDelayMsg(thirtyMinutePatientNoPaidTopic, null, MqDelayLevelEnum._30_MINUTE.getDelayLevel(), servicePackMqMsg);
        }
        String orderSn = orderByUserAndPack.getOrderSn();

        // 调用支付
        UnifiedOrderRequestBO build = UnifiedOrderRequestBO.builder()
                .userId(ucPatientId)
                // 订单号
                .orderSn(orderSn)
                // 商品名称
                .body(orderSn)
                // 用户OPEN id
                .openId(openId)
                // 用户ip
                .ip(cureServiceOrderPayInfoVO.getIp())
                // 订单金额
                .totalFee(orderByUserAndPack.getPrice())
                // 订单来源
                .origin(origin)
                //小程序支付写死，后续app上线需要判断是从哪里调用的
                .originType(UnifiedOrderRequestBO.ORIGIN_TYPE_MINI_PROGRAM)
                // 业务通知地址
                .notifyBusinessUrl(cureUrl + "/cure/pay/callback/service-pack")
                // 订单类型
                .orderType(BusiConstant.SERVICE_PACK_ORDERSN)
                //机构ID
                .agencyId(patientVO.getAgencyId())
                .build();
        log.info("build UnifiedOrderRequestBO over ,send to payment now. params:{}", build);
        UnifiedOrderResultBO pay;
        if (Boolean.TRUE.equals(useNewPay)) {
            pay = PayUtil.newPay(build, newPayFeign);
        } else {
            pay = PayUtil.oldPay(build, payFeign);
        }
        UnifiedOrderResultVO unifiedOrderResultVO = new UnifiedOrderResultVO();
        BeanUtils.copyProperties(pay, unifiedOrderResultVO);
        return CommonResponse.success(unifiedOrderResultVO);
    }


       @Override
    public String refund(String orderSn) {
        CureServicePackOrder orderByOrderSn = cureServicePackMapper.getOrderByOrderSn(orderSn);
        if (orderByOrderSn == null){
            log.error("退款的订单号不正确");
            return "退款的订单号不正确, 无法找到对应订单";
        }
        log.info("退款订单信息:{}", orderByOrderSn);
           if (Boolean.TRUE.equals(useNewPay)) {
               NewRefundRequestBO build = NewRefundRequestBO.builder()
                       .refundFee(orderByOrderSn.getPrice())
                       .orderSn(orderSn)
                       .totalFee(orderByOrderSn.getPrice())
                       .notifyBusinessWay(cureUrl + "/cure/refund/callback/service-pack")
                       .notifyType(2)
                       .build();
               newPayFeign.refund(build);
           } else {
               RefundRequestBO build = RefundRequestBO.builder().
                       refundFee(orderByOrderSn.getPrice()).
                       orderSn(orderSn).
                       totalFee(orderByOrderSn.getPrice()).
                       notifyBusinessUrl(cureUrl + "/cure/refund/callback/service-pack").
                       build();
               payFeign.refund(build);
           }
        return "退款成功，等待回调，请查看日志";
    }

    /**
     * order_sn		订单号                       feign
     * patient_id		患者id                 查询
     * uc_patient_id		患者用户中心id      header  _u
     * patient_name		患者名称              查询
     * doctor_id		医生id               入参
     * uc_doctor_id		医生用户中心id         查询
     * doctor_name		医生姓名              查询
     * price		支付金额                  创建时写入
     * wx_order_sn		微信支付流水号         回调时写入
     * order_status		订单状态             创建时写死，回调时修改
     * pack_id		服务包id                 入参
     * pay_time		支付时间                 回调时写入
     * created_at		创建(购买)时间       写死
     * updated_at		修改时间            写死 回调时更新
     * created_by		创建人              写死
     * update_by		修改人              写死
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void orderPayCallback(NotifyBusinessPayBO notifyBusinessPayBO) {
        log.info("get callback msg: {}", notifyBusinessPayBO);
        //1. 更新订单信息
        String orderSn = notifyBusinessPayBO.getOrderSn();
        String wxOrderSn = notifyBusinessPayBO.getChannelTradeSn();
        String payTime = notifyBusinessPayBO.getPayTime();
        Integer payStatus = notifyBusinessPayBO.getPayStatus();
        CureServicePackOrder cureServicePackOrder = cureServicePackMapper.getCureServicePackOrderByOrderSn(orderSn);
        Long packId = cureServicePackOrder.getPackId();
        Long patientId = cureServicePackOrder.getPatientId();
        Long ucPatientId = cureServicePackOrder.getUcPatientId();
        Integer packPrice = cureServicePackOrder.getPrice();
        //更新微信订单号
        cureServicePackOrder.setWxOrderSn(wxOrderSn);
        //更新支付状态
        if (payStatus == NotifyBusinessPayBO.PAY_SUCCESS) {
            cureServicePackOrder.setPayStatus(CureServicePackOrder.PAY_STATUS_SUCCEED);
            cureServicePackOrder.setOrderStatus(CureServicePackOrder.ORDER_STATUS_OVER);
        } else {
            cureServicePackOrder.setPayStatus(CureServicePackOrder.PAY_STATUS_FAILED);
        }

        //更新支付时间
        try {
            cureServicePackOrder.setPayTime(df.parse(payTime));
        } catch (ParseException e) {
            cureServicePackOrder.setPayTime(new Date(System.currentTimeMillis()));
        }
        //更新修改时间
        cureServicePackOrder.setUpdateAt(new Date(System.currentTimeMillis()));
        log.info("start update cureServicePackOrder msg :{}", cureServicePackOrder);
        Integer days = cureServicePackMapper.getDaysOfServicePack(packId);
        Date dayExpiredNew = getDay(new Date(System.currentTimeMillis()), days);
        cureServicePackOrder.setExpiredDate(dayExpiredNew);
        cureServicePackOrder.setUpdateBy(ucPatientId);
        cureServicePackMapper.updateCureServicePackOrder(cureServicePackOrder);

        //2.更新用户已购买服务包信息 暂不考虑服务包新增服务的情况
        updateOrder(ucPatientId, packId, patientId, packPrice, dayExpiredNew);
    }

    @Override
    public void handle24hNoPaidOrder(ServicePackMqMsg msg) {
        String orderSn = cureServicePackMapper.getOrderSnByUserAndPack(msg.getPackId(), msg.getUcPatientId());
        log.info("[handle24hNoPaidOrder] get key from db:{}", orderSn);
        if (orderSn == null){
            return;
        }
        CureServicePackOrder cureServicePackOrderByOrderSn = cureServicePackMapper.getCureServicePackOrderByOrderSn(orderSn);
        //订单状态为已取消，支付状态仍为待支付
        cureServicePackOrderByOrderSn.setOrderStatus(CureServicePackOrder.ORDER_STATUS_CANCELED);
        cureServicePackMapper.updateOrderStatus(cureServicePackOrderByOrderSn);
    }

    public void updateOrder(Long ucPatientId, Long packId, Long patientId, Integer packPrice, Date dayExpiredNew) {

        log.info("start update service pack msg");
        Integer hasBought = cureServicePackMapper.getNumOfServiceBought(packId, ucPatientId);
        if (hasBought != null && hasBought > 0) {
            //已购买 更新日期及剩余次数
            List<CureServiceBought> cureServiceBought = cureServicePackMapper.cureServicePackPreBuy(packId, ucPatientId);
            for (CureServiceBought svc : cureServiceBought) {
                //暂不考虑过期前续费，所以过期时间直接重置
                svc.setExpiredDate(dayExpiredNew);
                svc.setCurrentStatus(CureServiceBought.CURRENT_STATUS_BOUGHT);
                svc.setUpdateBy(ucPatientId);
                //暂时只能在过期后购买，过期后剩余次数清零重置
                svc.setNumberOfTimesLeft(svc.getQuantityOfService());
            }
            cureServicePackMapper.updateSvcPackPackBought(cureServiceBought);
        } else {
            //未购买，从关联表查询关联的service，然后插入bought表
            List<CureServiceBought> serviceModel = cureServicePackMapper.getServiceModel(packId);
            for (CureServiceBought svc : serviceModel) {
                svc.setPackPrice(packPrice);
                svc.setPackId(packId);
                svc.setPatientId(patientId);
                svc.setUcPatientId(ucPatientId);
                svc.setCurrentStatus(CureServiceBought.CURRENT_STATUS_BOUGHT);
                svc.setExpiredDate(dayExpiredNew);
                svc.setCreatedBy(ucPatientId);
            }
            cureServicePackMapper.insertIntoServiceBought(serviceModel);
        }
        ServicePackMqMsg servicePackMqMsg = new ServicePackMqMsg();
        servicePackMqMsg.setPackId(packId);
        servicePackMqMsg.setUcPatientId(ucPatientId);
        // rocketmq 30天延迟消息
        mqMessageHandler.sendDelayMsg(thirtyDaysUpdateTimesLeftTopic, null, MqDelayLevelEnum._30_DAY.getDelayLevel(), servicePackMqMsg);
    }

    public static Date getDay(Date date, Integer days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        date = calendar.getTime();
        return date;
    }

}
