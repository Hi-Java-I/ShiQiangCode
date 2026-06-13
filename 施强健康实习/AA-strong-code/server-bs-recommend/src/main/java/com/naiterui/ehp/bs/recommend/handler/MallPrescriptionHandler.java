package com.naiterui.ehp.bs.recommend.handler;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.im.RecommendInvalidMessage;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.model.request.cart.AddChineseMedicationCartRequest;
import com.drstrong.health.order.mq.model.prescription.PrescriptionAddCartMqMsg;
import com.drstrong.health.order.mq.model.prescription.PrescriptionInvalidMqMsg;
import com.drstrong.health.order.remote.api.cart.ShopCartRemoteApi;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bp.bo.b2c.VirtualGoodsDTO;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDetailDao;
import com.naiterui.ehp.bs.recommend.dto.im.SendPrescriptionInvalidMsgDTO;
import com.naiterui.ehp.bs.recommend.remote.plus.CureFeignPlus;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.vo.AddCartRecomVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 健康商城 处方相关业务MQ Handler
 * @Author zkp
 * @Date 2022/8/20 12:25
 **/
@Slf4j
@Service
public class MallPrescriptionHandler extends MqMessageHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private IMedicationRecomDetailDao medicationRecomDetailDao;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private ShopCartRemoteApi shopCartRemoteApi;

    /**
     * 发送中西药处方到商城的购物车
     * <p/> 供应链四期完成后,中西药都走这个方法添加
     *
     * @author liuqiuyi
     * @date 2023/9/19 14:42
     */
    public void sendAddCartMsg(MedicationRecom medicationRecom, Integer recommendType) {
        if (Objects.isNull(medicationRecom) ||
                Objects.isNull(medicationRecom.getId()) ||
                Objects.isNull(medicationRecom.getExpireAt()) ||
                Objects.isNull(medicationRecom.getUcPatientId()) ||
                Objects.isNull(medicationRecom.getAgencyId())) {
            log.warn("MallPrescriptionHandler sendAddCartMsg 参数为空");
            return;
        }

        PrescriptionAddCartMqMsg addCartMqMsg = PrescriptionAddCartMqMsg.builder()
                .prescriptionId(medicationRecom.getId())
                .agencyId(medicationRecom.getAgencyId())
                .expireAt(medicationRecom.getExpireAt())
                .ucPatientId(medicationRecom.getUcPatientId())
                .virtualGoods(medicationRecom.getVirtualGoodsDTO())
                .recommendType(recommendType)
                .build();
        log.info("MallPrescriptionHandler sendAddCartMsg, prescriptionAddCartMqMsg={}", addCartMqMsg);
        this.sendMsg(mqTopicConfig.getAddPrescriptionCartTopic(), null, addCartMqMsg);
    }

    /**
     * 同步加购物车
     *
     * @param medicationRecom
     * @param recommendType
     * @return
     */
    public void sendAddCartSync(MedicationRecom medicationRecom, Integer recommendType) {
        if (Objects.isNull(medicationRecom) ||
                Objects.isNull(medicationRecom.getId()) ||
                Objects.isNull(medicationRecom.getExpireAt()) ||
                Objects.isNull(medicationRecom.getUcPatientId()) ||
                Objects.isNull(medicationRecom.getAgencyId())) {
            log.warn("MallPrescriptionHandler sendAddCartSync 参数为空");
            return;
        }

        AddChineseMedicationCartRequest addChineseMedicationCartRequest = AddChineseMedicationCartRequest.builder()
                .prescriptionId(medicationRecom.getId())
                .agencyId(medicationRecom.getAgencyId())
                .expireAt(medicationRecom.getExpireAt())
                .ucPatientId(medicationRecom.getUcPatientId())
                .virtualGoods(medicationRecom.getVirtualGoodsDTO())
                .recommendType(recommendType)
                .build();
        log.info("MallPrescriptionHandler sendAddCartSync, addChineseMedicationCartRequest={}", addChineseMedicationCartRequest);
        shopCartRemoteApi.addChineseMedicationCart(addChineseMedicationCartRequest);
    }

    /**
     * 发送健康辅助方到商城的购物车
     * <p/> 供应链四期完成后,健康辅助方走这个方法添加到商城购物车
     *
     * @author liuqiuyi
     * @date 2023/9/19 14:42
     */
    public void sendHealthCartMsg(DrHealthPrescription prescription) {
        PrescriptionAddCartMqMsg addCartMqMsg = PrescriptionAddCartMqMsg.builder()
                .recommendType(AddCartRecomVO.HEALTH_TYPE)
                .prescriptionId(prescription.getId())
                .agencyId(prescription.getAgencyId())
                .ucPatientId(prescription.getUcPatientId())
                .expireAt(prescription.getExpireAt())
                .build();
        VirtualGoodsDTO virtualGoodsDTO = getTreatmentServiceFeeSettingLog(prescription);
        if (ObjectUtil.isNotNull(virtualGoodsDTO)) {
            addCartMqMsg.setVirtualGoods(virtualGoodsDTO);
        }
        addCartMqMsg.setUcUserId(prescription.getUcDoctorId());
        log.info("MallPrescriptionHandler sendAddCartMsg, prescriptionAddCartMqMsg={}", JSONUtil.toJsonStr(addCartMqMsg));
        this.sendMsg(mqTopicConfig.getAddPrescriptionCartTopic(), null, addCartMqMsg);
    }

    public void sendHealthCartSync(DrHealthPrescription prescription) {
        AddChineseMedicationCartRequest addChineseMedicationCartRequest = AddChineseMedicationCartRequest.builder()
                .prescriptionId(prescription.getId())
                .agencyId(prescription.getAgencyId())
                .expireAt(prescription.getExpireAt())
                .ucPatientId(prescription.getUcPatientId())
                .recommendType(AddCartRecomVO.HEALTH_TYPE)
                .build();
        VirtualGoodsDTO virtualGoodsDTO = getTreatmentServiceFeeSettingLog(prescription);
        if (ObjectUtil.isNotNull(virtualGoodsDTO)) {
            addChineseMedicationCartRequest.setVirtualGoods(virtualGoodsDTO);
        }
        log.info("MallPrescriptionHandler sendHealthCartSync, prescription={}", JSONUtil.toJsonStr(prescription));
        shopCartRemoteApi.addChineseMedicationCart(addChineseMedicationCartRequest);
    }

    public VirtualGoodsDTO getTreatmentServiceFeeSettingLog(DrHealthPrescription prescription) {
        VirtualGoodsDTO virtualGoodsDTO = null;
        TreatmentServiceFeeSettingLogRequest request = new TreatmentServiceFeeSettingLogRequest();
        request.setRecommendSn(prescription.getSerialNumber());
        List<TreatmentServiceFeeSettingLogResponse> feeSettingLogResponseList = cureFeignPlus.queryTreatmentServiceFeeSettingLogs(request);
        if (CollectionUtils.isEmpty(feeSettingLogResponseList) || Objects.isNull(feeSettingLogResponseList.get(0))) {
            return virtualGoodsDTO;
        }
        TreatmentServiceFeeSettingLogResponse response = feeSettingLogResponseList.get(0);
        virtualGoodsDTO = new VirtualGoodsDTO();
        virtualGoodsDTO.setSkuId(response.getSkuId());
        virtualGoodsDTO.setSkuCode(response.getSkuCode());
        virtualGoodsDTO.setQuantity(Math.toIntExact(response.getSettingValue()));
        virtualGoodsDTO.setProductType(ProductTypeEnum.VIRTUAL_GOODS.getCode());
        return virtualGoodsDTO;
    }


    /**
     * 处方作废
     *
     * @param medicationRecom
     * @param doctorName
     */
    public void sendChineseMedicationInvalidMsg(MedicationRecom medicationRecom, String doctorName) {
        if (Objects.isNull(medicationRecom.getId()) || Objects.isNull(medicationRecom.getUcPatientId()) || Objects.isNull(medicationRecom.getUcDoctorId())) {
            log.warn("MallPrescriptionHandler sendInvalidMsg 参数为空");
            return;
        }
        PrescriptionInvalidMqMsg prescriptionInvalidMqMsg = PrescriptionInvalidMqMsg.builder()
                .prescriptionId(medicationRecom.getId())
                .ucPatientId(medicationRecom.getUcPatientId())
                .ucDoctorId(medicationRecom.getUcDoctorId())
                .type(medicationRecom.getRecomType())
                .recommendInvalidMessage(bulidInvalidMessage(medicationRecom, doctorName))
                .build();
        log.info("MallPrescriptionHandler sendChineseMedicationInvalidMsg, prescriptionInvalidMqMsg={}", prescriptionInvalidMqMsg);
        this.sendMsg(mqTopicConfig.getInvalidPrescriptionTopic(), null, prescriptionInvalidMqMsg);
    }

    /**
     * 健康辅助方作废的 IM 消息
     *
     * @author liuqiuyi
     * @date 2024/8/29 21:38
     */
    public void sendHealthInvalidMsg(DrHealthPrescription healthPrescription) {
        RecommendInvalidMessage recommendInvalidMessage = RecommendInvalidMessage.builder()
                .prescriptionType(PrescriptionTypeEnum.HEALTH_TYPE.getCode())
                .patientId(healthPrescription.getPatientId())
                .doctorName(healthPrescription.getDoctorName())
                .serialNumber(healthPrescription.getSerialNumber())
                .price(BigDecimalUtil.F2Y(Long.valueOf(healthPrescription.getTotalPrice())).toString())
                .recomId(healthPrescription.getId())
                .build();
        PrescriptionInvalidMqMsg prescriptionInvalidMqMsg = PrescriptionInvalidMqMsg.builder()
                .prescriptionId(healthPrescription.getId())
                .ucPatientId(healthPrescription.getUcPatientId())
                .ucDoctorId(healthPrescription.getUcDoctorId())
                .type(MedicationRecom.RECOM_TYPE_HEALTH)
                .recommendInvalidMessage(recommendInvalidMessage)
                .build();
        log.info("MallPrescriptionHandler sendHealthInvalidMsg, healthPrescription={}", JSONUtil.toJsonStr(prescriptionInvalidMqMsg));
        this.sendMsg(mqTopicConfig.getInvalidPrescriptionTopic(), null, prescriptionInvalidMqMsg);
    }

    /**
     * 联合处方作废的 IM 消息
     *
     * @author liuqiuyi
     * @date 2024/8/29 21:38
     */
    public void sendPrescriptionInvalidMsg(SendPrescriptionInvalidMsgDTO sendPrescriptionInvalidMsgDTO) {
        RecommendInvalidMessage recommendInvalidMessage = RecommendInvalidMessage.builder()
                .prescriptionType(PrescriptionTypeEnum.PARENT_PRESCRIPTION_TYPE.getCode())
                .patientId(sendPrescriptionInvalidMsgDTO.getPatientId())
                .doctorName(sendPrescriptionInvalidMsgDTO.getDoctorName())
                .serialNumber(sendPrescriptionInvalidMsgDTO.getParentPrescriptionSn())
                .build();
        PrescriptionInvalidMqMsg prescriptionInvalidMqMsg = PrescriptionInvalidMqMsg.builder()
                .ucPatientId(sendPrescriptionInvalidMsgDTO.getUcPatientId())
                .ucDoctorId(sendPrescriptionInvalidMsgDTO.getUcDoctorId())
                .type(PrescriptionTypeEnum.PARENT_PRESCRIPTION_TYPE.getCode())
                .recommendInvalidMessage(recommendInvalidMessage)
                .build();
        log.info("MallPrescriptionHandler sendPrescriptionInvalidMsg, healthPrescription={}", JSONUtil.toJsonStr(prescriptionInvalidMqMsg));
        this.sendMsg(mqTopicConfig.getInvalidPrescriptionTopic(), null, prescriptionInvalidMqMsg);
    }


    /**
     * 西药处方作废
     * @param medicationRecom
     * @param doctorName
     * @param orderSn
     */
    public void sendWesternInvalidMsg(MedicationRecom medicationRecom, String doctorName, String orderSn) {
        if (Objects.isNull(medicationRecom.getId()) || Objects.isNull(medicationRecom.getUcPatientId()) || Objects.isNull(medicationRecom.getUcDoctorId())) {
            log.warn("MallPrescriptionHandler sendInvalidMsg 参数为空");
            return;
        }
        if(Objects.isNull(orderSn)){
            log.warn("MallPrescriptionHandler sendWesternInvalidMsg 处方未购 无需发送取消订单消息 prescriptionId：{}", medicationRecom.getId());
            return;
        }
        PrescriptionInvalidMqMsg prescriptionInvalidMqMsg = PrescriptionInvalidMqMsg.builder()
                .b2cOrderSn(orderSn)
                .prescriptionId(medicationRecom.getId())
                .ucPatientId(medicationRecom.getUcPatientId())
                .ucDoctorId(medicationRecom.getUcDoctorId())
                .type(medicationRecom.getRecomType())
                .recommendInvalidMessage(bulidInvalidMessage(medicationRecom, doctorName))
                .build();
        log.info("MallPrescriptionHandler sendInvalidMsg, prescriptionInvalidMqMsg={}", prescriptionInvalidMqMsg);
        this.sendMsg(mqTopicConfig.getInvalidPrescriptionTopic(), null, prescriptionInvalidMqMsg);
    }




    private RecommendInvalidMessage bulidInvalidMessage(MedicationRecom medicationRecom, String doctorName) {
        String recomTotalPrice = "0";
        if (medicationRecom.getRecomType().equals(MedicationRecom.RECOM_TYPE_WESTERN)) {
            List<MedicationRecomDetail> medicationRecomDetails = medicationRecomDetailDao.getDetailsByRecomId(medicationRecom.getId());
            Integer totalPrice = medicationRecomDetails.stream().reduce(0, (x, y) -> x + ((y.getQuantity() == null ? 0 : y.getQuantity()) * (y.getSalePrice() == null ? 0 : y.getSalePrice())), Integer::sum);
            recomTotalPrice = BigDecimal.valueOf(Integer.valueOf(totalPrice)).divide(new BigDecimal(100)).toString();
        } else if (medicationRecom.getRecomType().equals(MedicationRecom.RECOM_TYPE_CHINESE)) {
            recomTotalPrice = BigDecimal.valueOf(Long.valueOf(medicationRecom.getPrescriptionAmount() == null ? 0 : medicationRecom.getPrescriptionAmount())).divide(new BigDecimal(100)).toString();
        }
        String finalRecomTotalPrice = recomTotalPrice;
        //构建处方作废自定义消息体
        return new RecommendInvalidMessage() {
            {
                setPrescriptionType(medicationRecom.getRecomType());
                setPatientId(medicationRecom.getPatientId());
                setDoctorName(doctorName);
                setSerialNumber(medicationRecom.getSerialNumber());
                setPrice(finalRecomTotalPrice);
                setRecomId(medicationRecom.getId());
            }
        };

    }
}
