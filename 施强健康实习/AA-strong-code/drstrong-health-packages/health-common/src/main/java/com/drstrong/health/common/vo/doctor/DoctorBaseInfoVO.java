package com.drstrong.health.common.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DoctorBaseInfoVO {
    /**
     * 主键：
     */
    private Long id;

    /**
     *  用户中心用户id
     */
    private Long ucUserId;

    /**
     * 联系电话：
     */
    private String phone;

    /**
     * 姓名：
     */
    private String name;

    /**
     * 科室id
     */
    private Integer departmentId;

    /**
     * 科室名
     */
    private String departmentName;


    /**
     * 职称
     */
    private Integer titleId;


    /**
     * 职称名
     */
    private String titleName;


    /**
     * 医院id
     */
    private Integer hospitalId;
    /**
     * 医院名
     */
    private String hospitalName;

    /**
     * 城市id
     */
    private Integer cityId;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 身份证
     */
    private String idCard;

    /**
     * 工作证
     */
    @ApiModelProperty(value = "工作证")
    private LicenceVO emCard;
    /**
     * 医师职业证书
     */
    @ApiModelProperty(value = "医师职业证书")
    private LicenceVO medical;


}
