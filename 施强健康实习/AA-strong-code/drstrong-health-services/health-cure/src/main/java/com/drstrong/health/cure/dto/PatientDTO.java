package com.drstrong.health.cure.dto;


import lombok.Data;


/**
 * @author xialiang
 * @Description
 * @date Created in 20:12 2021/9/8
 */
@Data
public class PatientDTO {

    /**
     * 唯一标识
     */
    private Long patientId;
    /**
     * 用户中心id
     */
    private Long ucPatientId;
    /**
     * 真实姓名
     */
    private String name;

    /**
     * 微信openId
     */
    private String openId;

    /**
     * 微信unionId
     */
    private String unionId;

    /**
     * 性别
     */
    private Integer gender;
    /**
     * 年龄
     */
    private String age;
    /**
     * 手机号
     */
    private Long mobile;
}
