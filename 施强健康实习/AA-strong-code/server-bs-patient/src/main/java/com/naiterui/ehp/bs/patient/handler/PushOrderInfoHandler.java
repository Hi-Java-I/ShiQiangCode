package com.naiterui.ehp.bs.patient.handler;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.PatientReservation;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bs.patient.enums.CancelTypeEnum;
import com.naiterui.ehp.bs.patient.enums.ReservationStatusEnum;
import com.naiterui.ehp.bs.patient.prodocl.crm.SynBaseInfo;
import com.naiterui.ehp.bs.patient.prodocl.crm.SynOrderInfo;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;

public class PushOrderInfoHandler {

    public static final String SAND = ConfigKeyUtil.getString(PatientConstant.SYN_CRM_MD5_SAND);

    public static final String SYS = "system";

    private static final Logger LOGGER = LoggerFactory.getLogger(PushOrderInfoHandler.class);

    /**
     * 创建订单同步数据
     * PushOrderInfoHandler.buildSynBaseInfo()
     *
     * @param doctor
     * @param patient
     * @param patientReservation
     * @param isPay
     * @param cancelType
     *
     * @return
     *
     * @Author YongYang
     * @Date 2016年8月1日
     * @since 1.0.0
     */
    public static SynBaseInfo buildSynBaseInfo(Doctor doctor, Patient patient, PatientReservation patientReservation, boolean isPay,
                                               Integer cancelType, boolean part, long currentTime) {

        SynBaseInfo synBaseInfo = new SynBaseInfo();
        try {
            StringBuilder content = new StringBuilder();
            content.append(patientReservation.getOrderSn());
            content.append(SAND);
            String sign = MD5.md5(content.toString());
            synBaseInfo.setSign(sign);
            synBaseInfo.setOrderid(patientReservation.getOrderSn());
            synBaseInfo.setOrderStatus(patientReservation.getStatus());
            synBaseInfo.setTimestamp(new Date(currentTime));

            SynOrderInfo synOrderInfo = new SynOrderInfo();
            synOrderInfo.setReserveTime(new Date(patientReservation.getStartAt()));
            synOrderInfo.setOrderTime(patientReservation.getCreatedAt());
            synOrderInfo.setOrderPrice(patientReservation.getCharge() * 0.01 + "");
            synOrderInfo.setPayOrderSn(patientReservation.getPayOrderSn());
            synOrderInfo.setPayType(4);
            if (doctor != null && part) {
                synOrderInfo.setDrName(doctor.getName());
                synOrderInfo.setDrId(doctor.getId().toString());

            }
            if (patient != null && part) {
                synOrderInfo.setRefundAccount(patient.getNickName());
                synOrderInfo.setPatientName(StringUtils.isBlank(patient.getName()) ? patient.getNickName() : patient.getName());

                synOrderInfo.setPatientSex(patientReservation.getGender());
                synOrderInfo.setPatientAge(patientReservation.getAge());
                synOrderInfo.setPatientMobile(patient.getPhone());

            }

            if (patient != null) {
                synOrderInfo.setPatientId(patient.getId().toString());
            }

            // 支付
            if (isPay) {

                synOrderInfo.setPayStatus(1);
                if (cancelType == null) {
                    synOrderInfo.setIsRefund(0);
                }
                // 取消码
                else {
                    synOrderInfo.setIsRefund(1);
                    synOrderInfo.setCancelType(cancelType);
                    synOrderInfo.setCancelDescribe(patientReservation.getCancelCode());

                    if (SynOrderInfo.SYS_CANCEL.intValue() == cancelType.intValue()) {
                        synOrderInfo.setCancelType(cancelType);
                        synOrderInfo.setCancelName(SYS);

                    } else if (SynOrderInfo.DOCTOR_CANCEL.intValue() == cancelType.intValue()) {
                        synOrderInfo.setCancelName(doctor.getName());
                    } else if (SynOrderInfo.PATIENT_CANCLE.intValue() == cancelType.intValue()) {
                        synOrderInfo.setCancelName(StringUtils.isBlank(patient.getName()) ? patient.getNickName() : patient.getName());
                    }

                }
            }
            // 未支付
            else {
                synOrderInfo.setPayStatus(0);
                if (cancelType != null) {
                    synOrderInfo.setCancelType(cancelType);
                    synOrderInfo.setCancelDescribe(patientReservation.getCancelCode());
                    if (SynOrderInfo.SYS_CANCEL.intValue() == cancelType.intValue()) {
                        synOrderInfo.setCancelType(cancelType);
                        synOrderInfo.setCancelName(SYS);
                        if (patientReservation.getCancelType().intValue() == CancelTypeEnum.NON_PAY.getType().intValue()) {
                            synOrderInfo.setCancelDescribe(SynOrderInfo.NON_PAY_DESCRIBE);
                        }
                    } else if (SynOrderInfo.DOCTOR_CANCEL.intValue() == cancelType.intValue()) {
                        synOrderInfo.setCancelName(doctor.getName());
                    } else if (SynOrderInfo.PATIENT_CANCLE.intValue() == cancelType.intValue()) {
                        synOrderInfo.setCancelName(StringUtils.isBlank(patient.getName()) ? patient.getNickName() : patient.getName());
                    }
                }
            }

            synOrderInfo.setConditionDescribe(patientReservation.getContext());
            synBaseInfo.setOrder(synOrderInfo);

        } catch (Exception e) {
            LOGGER.error("PushOrderInfoHandler Method BuildSynBaseInfo Create SynBaseInfo ERR OrderSn:{}", patientReservation.getOrderSn(), e);
        }
        return synBaseInfo;
    }

    /**
     * 校验订单信息
     * PushOrderInfoHandler.validateSynBaseInfo()
     *
     * @param synBaseInfo
     *
     * @return
     *
     * @Author YongYang
     * @Date 2016年8月18日
     * @since 1.0.0
     */
    public static boolean validateSynBaseInfo(SynBaseInfo synBaseInfo) {

        if (StringUtils.isBlank(synBaseInfo.getOrderid())) {
            return false;
        }

        if (StringUtils.isBlank(synBaseInfo.getSign())) {
            return false;
        }

        if (synBaseInfo.getOrderStatus() == null && synBaseInfo.getOrderStatus().intValue() <= 0) {
            return false;
        }

        if (synBaseInfo.getTimestamp() == null) {
            return false;
        }

        SynOrderInfo synOrderInfo = synBaseInfo.getOrder();

        // 已支付
        if (synBaseInfo.getOrder().getPayStatus() == 1) {

            if (synOrderInfo.getPayType() == null) {
                return false;
            }

            if (synOrderInfo.getPayStatus() == null) {
                return false;
            }

            if (StringUtils.isBlank(synOrderInfo.getPayOrderSn())) {
                return false;
            }

            if (StringUtils.isBlank(synOrderInfo.getOrderPrice())) {
                return false;
            }

        }

        // 已取消
        if (ReservationStatusEnum.CANCEL.getStatus().intValue() == synBaseInfo.getOrderStatus().intValue()) {

            if (synOrderInfo.getPatientId() == null) {
                return false;
            }

            if (synOrderInfo.getCancelDescribe() == null) {
                return false;
            }

        }

        return true;
    }
}
