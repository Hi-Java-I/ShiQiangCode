/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 医生备案-认证信息
 * @author Ldl 
 * @since 1.0.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorRecordDTO {

    /**
     * 证件子类型-大陆
     */
    public static final int SUB_TYPE_MAINLAND = 41;

    /**
     * 证件子类型-港澳台
     */
    public static final int SUB_TYPE_HONG_KONG_MACAO_TAIWAN = 42;

    private String certNo;// 身份证号
    private String phone;// 医生手机号
    private String doctorName;// 医生姓名
    private Long doctorId;// 医生ID
    private Long ucUserId;//用户中心Id

    @ApiModelProperty(value = "证件子类型 0 默认值 41 大陆身份证 42 港澳台身份证")
    private Integer subType;

}
