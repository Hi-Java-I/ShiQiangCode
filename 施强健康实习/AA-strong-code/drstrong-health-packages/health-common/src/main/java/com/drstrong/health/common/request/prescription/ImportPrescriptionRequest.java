package com.drstrong.health.common.request.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 处方查询request
 *
 * @author zhangzhenwu
 * @since 2023-12-13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImportPrescriptionRequest implements Serializable {

    private static final long serialVersionUID = -8467566304834570381L;

    /**
     * 查询类型
     */
    @ApiModelProperty("查询类型1:协定方 2:历史处方 3:常用方")
    @NotNull(message = "查询类型不能为空")
    private Integer searchType;

    /**
     * 处方id
     */
    @ApiModelProperty("处方实例id")
    private Long recommendId;

    /**
     * 处方实例流水编号
     */
    @ApiModelProperty("处方实例流水编号")
    private String serialNumber;

    /**
     * 处方id
     */
    @ApiModelProperty("处方id")
    private Long prescriptionId;

    /**
     * 处方编号
     */
    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    /**
     * 常用方id
     */
    @ApiModelProperty("常用方id")
    private Long commonPrescriptionId;

    /**
     * 处方名称
     */
    @ApiModelProperty("处方名称")
    private String prescriptionName;

    /**
     * 医生id
     */
    @ApiModelProperty("医生id")
    private Long doctorId;

    /**
     * 患者id
     */
    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("医生用户中心ID(兼容)")
    private Long ucDoctorId;

    @ApiModelProperty("角色ID(兼容)")
    private Integer roleId;
}