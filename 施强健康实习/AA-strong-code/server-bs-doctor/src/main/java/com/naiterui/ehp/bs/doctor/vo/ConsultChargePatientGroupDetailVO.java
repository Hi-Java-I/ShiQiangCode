/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 图文咨询收费患者分组详情
 * @author guoyongxiang
 * @since 2.7.0
 */
@ApiModel
@Data
@Builder
@Accessors(chain = true)
@AllArgsConstructor
public class ConsultChargePatientGroupDetailVO {

    @ApiModelProperty(value = "患者ID")
    /** 患者ID */
    private Long patientId;

    @ApiModelProperty(value = "UC患者ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名")
    /** 患者姓名 */
    private String name;

    @ApiModelProperty(value = "与name的区别：不会被remarkName替换，有真实姓名则为真实姓名，没有则为昵称")
    private String realName;

    @ApiModelProperty(value = "患者备注名")
    private String remarkName;

    @ApiModelProperty(value = "头像")
    /** 头像 */
    private String headUrl;

    @ApiModelProperty(value = "年龄")
    /** 年龄 */
    private Integer age;

    @ApiModelProperty(value = "性别")
    /** 性别 */
    private Integer gender;

    @ApiModelProperty(value = "图文咨询诊金(单位分)")
    /** 图文咨询诊金(单位分) */
    private Integer consultCost;

    @ApiModelProperty("患者图文咨询费用信息，单位已转换")
    private CureConsultFeeResponse cureConsultFeeResponse;

    public ConsultChargePatientGroupDetailVO() {
        super();
    }

    public ConsultChargePatientGroupDetailVO(Long patientId, String name, String headUrl, Integer age, Integer gender, Integer consultCost) {
        super();
        this.patientId = patientId;
        this.name = name;
        this.headUrl = headUrl;
        this.age = age;
        this.gender = gender;
        this.consultCost = consultCost;
    }
}
