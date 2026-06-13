package com.drstrong.health.cure.constants;

public interface RedisConstant {
    /**
     * 问诊存在key，CURE:CONSULT:doctorId:patientId
     */
    public static final String CONSULT_EXIST_PREFIX = "CURE:CONSULT:%d:%d";
    /**
     * 问诊次数
     */
    public static final String CONSULT_TIMES_PREFIX = "CURE:CONSULT:TIMES:%d:%d";

    /**
     * 服务包预约服务的流水号自增key
     */
    public static final String SERVICE_PACKAGE_RESERVE_PREFIX = "CURE:RESERVE:AUTOINCREMENT";

    /**
     * 服务包预约服务的流水号自增key
     */
    public static final String OFFLINE_REGISTRATION_RESERVE_PREFIX = "CURE:REGISTRATION:AUTOINCREMENT";


    public static final String DOCTOR_REJECT_CONSULT = "CURE:CONSULT:DOCTOR:REJECT:%d";

    public static final String DOCTOR_ACCEPT_CONSULT = "CURE:CONSULT:DOCTOR:ACCEPT:%d";

    public static final String DOCTOR_CLOSE_CONSULT = "CURE:CONSULT:DOCTOR:CLOSE:%d";

    public static final String DOCTOR_CANCEL_CONSULT = "CURE:CONSULT:DOCTOR:CANCEL:%d";

    /**
     * 预约挂号服务的流水号自增key
     */
    public static final String APPOINT_REGISTER_RESERVE_PREFIX = "APPOINT:REGISTER:AUTOINCREMENT";

    public static String getConsultExistKey(Long doctorId, Long patientId){
        return String.format(CONSULT_EXIST_PREFIX, doctorId, patientId);
    }
    public static String getConsultTimesKey(Long doctorId, Long patientId){
        return String.format(CONSULT_TIMES_PREFIX, doctorId, patientId);
    }

    public static String getDoctorRejectConsultKey(Long consultId){
        return String.format(DOCTOR_REJECT_CONSULT, consultId);
    }

    public static String getDoctorAcceptConsultKey(Long consultId){
        return String.format(DOCTOR_ACCEPT_CONSULT, consultId);
    }

    public static String getDoctorCloseConsultKey(Long consultId){
        return String.format(DOCTOR_CLOSE_CONSULT, consultId);
    }

    public static String getDoctorCancelConsultKey(Long consultId){
        return String.format(DOCTOR_CANCEL_CONSULT, consultId);
    }

}
