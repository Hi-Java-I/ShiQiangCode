/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo.certification;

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

    private String certNo;// 身份证号
    private String phone;// 医生手机号
    private String doctorName;// 医生姓名
    private Long doctorId;// 医生ID
    private Long ucUserId;//用户中心Id

    @ApiModelProperty(value = "证件子类型 0 默认值 41 大陆身份证 42 港澳台身份证")
    private Integer subType;

}
