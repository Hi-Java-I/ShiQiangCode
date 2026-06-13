//package com.naiterui.ehp.bs.cms.modules.oms.enums;
//
//public enum ConsultSourceEnum {
//
//    ONLINE_CONSULT(0,"在线问诊"),
//    OFFLINE_RESERVE(1,"复诊预约"),
//    /**
//     * 绑定项目医生团队-医生发起免费问诊
//     */
//    DOCTOR_TEAM_CONSULT(2, "项目问卷咨询（医生团队）"),
//    /**
//     * 绑定项目医生-患者发起免费问诊
//     */
//    PROJECT_BIND_CONSULT(3, "项目问卷咨询（医生个人）"),
//    DOCTOR_XUFANG(6,"续方(医生)"),
//    PATIENT_XUFANG(7,"续方(患者)"),
//    PRE_MEDICAL_RECORD(8,"预病历"),
//    SMART_PRESCRIPTION(9,"智能处方"),
//    PATIENT_AUTO_RENEWAL(10, "自动续方(患者)")
//    ;
//
//
//    private int value;
//    private String desc;
//
//    public int getValue() {
//        return value;
//    }
//
//    public void setValue(int value) {
//        this.value = value;
//    }
//
//    public String getDesc() {
//        return desc;
//    }
//
//    public void setDesc(String desc) {
//        this.desc = desc;
//    }
//
//    ConsultSourceEnum(int value, String desc) {
//        this.value = value;
//        this.desc = desc;
//    }
//
//    public static String getStatusById(Integer value) {
//        for (ConsultSourceEnum payStatus : ConsultSourceEnum.values()) {
//            if (value.equals(payStatus.getValue())) {
//                return payStatus.getDesc();
//            }
//        }
//        return null;
//    }
//}
