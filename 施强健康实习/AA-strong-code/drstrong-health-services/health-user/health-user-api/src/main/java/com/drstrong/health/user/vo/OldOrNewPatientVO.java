package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/4/27 15:27
 * @ClassName: OldOrNewPatientVO
 * @Description : 新老患者VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("新老患者VO类")
public class OldOrNewPatientVO {

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("真实姓名")
    private String realName;

    @ApiModelProperty("性别，0女，1男，2未知")
    private Integer gender;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("身份证")
    private String idCard;

    @ApiModelProperty("头像")
    private String headUrl;

    @ApiModelProperty("收货地址")
    private List<ShippingInfoVO> shippingInfoVOList;

    @ApiModelProperty("患者状态，1-未注册，2-未绑定医生，3-已绑定医生")
    private Integer patientBindStatus;
}
