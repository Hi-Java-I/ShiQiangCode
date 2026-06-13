//package com.drstrong.health.order.model.old;
//
//import lombok.*;
//
//import javax.persistence.Column;
//import javax.persistence.Entity;
//import javax.persistence.Table;
//import java.util.Date;
//
//@Data
//public class DrHealthPrescription{
//
//    private Long id;
//
//    /**
//     * 辅助方流水号
//     */
//    private String serialNumber;
//    /**
//     * 辅助方名称
//     */
//    private String recomName;
//
//    private Long doctorId;
//
//    private String doctorName;
//
//    private Long patientId;
//
//    private String patientName;
//
//    /** 患者年龄*/
//    private Integer patientAge;
//
//    /** 患者年龄单位*/
//    private String patientAgeUnit;
//
//    /** 患者性别 0:女,1:男 */
//    private Integer patientGender;
//
//    /**
//     * 问诊会话ID
//     */
//    private Long sessionId;
//    /**
//     * 辅助方总金额：以分为单位
//     */
//    private Integer totalPrice;
//
//    /**
//     * 辅助方状态，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
//     */
//    private Integer status;
//
//    /**
//     * 机构id，关联cms_record_agency表 1:海南 2：桐庐
//     */
//    private Integer agencyId;
//    /**
//     * 代表id
//     */
//    private Long businessId;
//
//    /**
//     * 用户中心患者ID
//     */
//    private Long ucPatientId;
//
//
//    /**
//     * 用户中心医生id
//     */
//    private Long ucDoctorId;
//
//    /**
//     * 辅助方商品类型(0-自营;1-三方)
//     */
//    private Integer productType = 0;
//
//    private Date expireAt;
//
//    private Integer invalid = 0;
//
//    private Date invalidAt;
//}
