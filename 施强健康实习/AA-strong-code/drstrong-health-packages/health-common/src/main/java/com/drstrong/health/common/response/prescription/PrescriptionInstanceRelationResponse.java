package com.drstrong.health.common.response.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author liuqiuyi
 * @date 2024/9/3 11:15
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("处方实例关联关系 响应值")
public class PrescriptionInstanceRelationResponse implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("处方实例id(处方实例表(dr_medication_recom)id)")
    private Long instanceId;

    @ApiModelProperty("处方实例编号(处方实例表(dr_medication_recom)serial_number)")
    private String instanceSn;

    @ApiModelProperty("处方实例类型 1:西医处方 2:中医处方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceType;

    @ApiModelProperty("处方实例业务类型 0:普通方 1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceBusinessType;

    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ApiModelProperty("关联父编号(处方实例无父子关系默认-1)")
    private String parentSn;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生uc_id")
    private Long ucDoctorId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者uc_id")
    private Long ucPatientId;
    /**
     *  就诊人ID
     */
    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;


    @ApiModelProperty("修改状态 0：未修改  1：已修改")
    private Integer modifyState;

    @ApiModelProperty("医生团队id")
    private Long doctorTeamId;

    @ApiModelProperty("处方实例推送状态0：未推送 1：已推送")
    private Integer sendState;

    @ApiModelProperty("开方实例数量")
    private Integer instanceNum;

    @ApiModelProperty("购买状态 0:未购 1:部分购买 2:全部购买")
    private Integer buyState;

    @ApiModelProperty("机构id")
    private Integer agencyId;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;
}
