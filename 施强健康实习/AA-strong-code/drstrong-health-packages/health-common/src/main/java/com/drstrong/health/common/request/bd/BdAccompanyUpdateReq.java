package com.drstrong.health.common.request.bd;

import com.drstrong.health.common.vo.bd.BdAccompanyExtInfoVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author liuyi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BdAccompanyUpdateReq {
    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("姓名")
    private String patientName;

    @ApiModelProperty("性别 0女 1男 2未知")
    private Integer gender;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("身份证号")
    private String idCard;

    @ApiModelProperty("就诊日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date visitTime;

    @ApiModelProperty("患者状态（0-待补充信息 1-已完善待绑定 2-已绑定待确认复诊 3-已确认复诊）")
    private Integer patientStatus;

    @ApiModelProperty("扫描时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date scanTime;

    @ApiModelProperty("患者ucId")
    private Long patientUcUserId;

    @ApiModelProperty("扩展信息")
    private List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList;

    @ApiModelProperty("地址信息")
    private BdShippingInfoParamVO shippingInfoParamVO;

    @ApiModelProperty("是否跳过身份证认证")
    private Boolean skipIdCard = false;

    @ApiModelProperty("是否跳过姓名认证")
    private Boolean skipPatientName = false;

    @ApiModelProperty("操作人")
    private Long operator;

}
