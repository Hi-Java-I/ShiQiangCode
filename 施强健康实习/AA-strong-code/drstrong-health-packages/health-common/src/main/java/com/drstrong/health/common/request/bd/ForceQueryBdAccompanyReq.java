package com.drstrong.health.common.request.bd;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;
import java.util.Date;

/**
 * @author liuyi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ForceQueryBdAccompanyReq {

    @NotNull(message = "医生ID不能为空")
    @ApiModelProperty("医生id")
    private Long doctorId;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误")
    @ApiModelProperty("手机号")
    private String phone;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 30, message = "姓名长度超过限制")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5a-zA-Z.,，。]+$", message = "姓名包含非法字符")
    @ApiModelProperty("姓名")
    private String patientName;

    @NotNull(message = "性别不能为空")
    @Range(min = 0, max = 2, message = "性别参数不合法")
    @ApiModelProperty("性别 0女 1男 2未知")
    private Integer gender;

    @NotNull(message = "年龄不能为空")
    @Min(value = 0, message = "年龄不合法")
    @ApiModelProperty("年龄")
    private Integer age;

//    @Pattern(regexp = "^[0-9X]{18}$", message = "身份证号格式错误")
    @ApiModelProperty("身份证号")
    private String idCard;

    @ApiModelProperty("患者状态（0-待补充信息 1-已完善待绑定 2-已绑定待确认复诊 3-已确认复诊）")
    private Integer patientStatus;

    @NotNull(message = "就诊日期不能为空")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date visitTime;

    @ApiModelProperty("扫码时间")
    private Date scanTime;

    @ApiModelProperty("患者ucId")
    private Long patientUcUserId;

    @ApiModelProperty("录入来源：1提前录入 2当日录入 3扫码录入 4确认复诊录入5预病历后置录入")
    private Integer inputSource;

    @ApiModelProperty("头像地址")
    private String headUrl;

    @ApiModelProperty("是否新患者：0-否 1-是")
    private Integer isNew;

    @ApiModelProperty("操作人BD")
    private Long bdUcUserId;

}
