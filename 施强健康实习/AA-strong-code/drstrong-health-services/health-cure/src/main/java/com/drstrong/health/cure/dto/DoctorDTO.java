package com.drstrong.health.cure.dto;

import lombok.Data;

/**
 * @author xialiang
 * @Description
 * @date Created in 14:37 2021/9/7
 */
@Data
public class DoctorDTO {

    /**
     * 医生ID
     */
    private Long id;
    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;
    /**
     * 医生姓名
     */
    private String name;
    /**
     * 医生科室
     */
    private String departmentName;
    /**
     * 医生医院
     */
    private String hospitalName;
    /**
     * 医院id
     */
    private Long hospitalId;
    /**
     * 医生职称
     */
    private String academicTitle;

    /**
     * 医生头像
     */
    private String headUrl;
}
