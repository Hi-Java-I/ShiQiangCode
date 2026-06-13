package com.drstrong.health.cure.enums;

/**
 * 服务枚举
 * @author xialiang
 * @Description
 * @date Created in 11:29 2021/9/16
 */
public enum CureServiceEnum {
    /**
     * 问诊服务
     */
    ONLINE_COMM(1, 1, "线上快速沟通"),
    /**
     * 预约服务
     */
    OUTPATIENT_APPOINTMENT(2,0, "门诊预约") ,
    CHECK_APPOINTMENT(2,1, "检查预约"),
    SURGERY_APPOINTMENT(2,2, "手术预约"),
    REVISIT_REGISTRATION(2,3, "复诊预约"),
    APPOINT_REGISTER_REGISTRATION(2,4, "预约挂号"),
    // REVISIT_REGISTRATION(2,4, "复诊预约"),
    /**
     * 检查服务
     */
    ORDINARY_INSPECTION(3,1,"一般检查"),
    ADVANCED_INSPECTION(3,2,"高级检查"),
    /**
     * 诊疗服务
     */
    CONDITION_ASSESSMENT(4, 1, "面对面病情评估"),
    CHECKLIST_INTERPRETATION(4, 2, "检查单解读"),
    /**
     * 诊后指导服务
     */
    MEDICATION_GUIDANCE(5,1,"用药指导"),
    REHABILITATION_GUIDANCE(5,2,"康复指导"),
    MEDICATION_RENEWAL(5,3,"用药续方"),
    /**
     * 健康管理服务
     */
    FULL_COURSE_FOLLOW_UP(6,1,"全病程跟踪"),
    REVISIT_REMINDER(6,2,"复诊提醒"),
    HEALTH_COURSE(6,3,"健康课程");
    /**
     *服务大类id
     */
    private Integer typeCode;
    /**
     * 服务内部编号
     * 现在只有预约服务中是3种预约集成在了一个接口中，所以有内部id
     */
    private Integer businessCode;
    /**
     * 服务名称
     */
    private String serviceName;
    public static CureServiceEnum getReserveName(Integer code){
        switch (code){
            case 0:
                return OUTPATIENT_APPOINTMENT;
            case 1:
                return CHECK_APPOINTMENT;
            case 2:
            default:
                return SURGERY_APPOINTMENT;
        }
    }



    CureServiceEnum(Integer typeCode, Integer businessCode, String serviceName) {
        this.typeCode = typeCode;
        this.businessCode = businessCode;
        this.serviceName = serviceName;
    }

    public Integer getTypeCode() {
        return typeCode;
    }

    public Integer getBusinessCode() {
        return businessCode;
    }

    public String getServiceName() {
        return serviceName;
    }

}
