package com.naiterui.ehp.bs.recommend.vo.mall;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author: zkp
 * @date: 2021/12/2
 */

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "MallPrescriptionVO", description = "中、西药处方信息（健康商城使用）")
public class MallPrescriptionVO {

    @ApiModelProperty(value = "处方id")
    private Long prescriptionId;

    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

    @ApiModelProperty("类型:0 普通处方、1 协定方")
    private Integer businessType;

    @ApiModelProperty("剂量类型:1-颗粒剂量,2-饮片剂量")
    private Integer dosageType;

    @ApiModelProperty("处方名字")
    private String prescriptionName;

    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "协定方实例单价(分)")
    private Long agreementPrice;

    @ApiModelProperty(value = "处方状态 0-未购 1-已购")
    private Integer status;

    @ApiModelProperty(value = "0-未作废 1-已作废")
    private Integer invalid;

    @ApiModelProperty(value = "医生id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者id ")
    private Long ucPatientId;

    private Long doctorId;

    private String doctorName;

    private Long patientId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireAt;

    private Integer agencyId;

    @ApiModelProperty(value = "处方类型：1 西药处方 2 中药处方 ")
    private Integer recomType;

    @ApiModelProperty(value = "中药处方缩略图 ")
    private String thumbnail;

    @ApiModelProperty(value = "中药贴数 ")
    private Integer postsNum;

    @ApiModelProperty(value = "中药数量（味）")
    private Integer medicinalNum;

    @ApiModelProperty(value = "中药开方总金额 单位：分")
    private Integer prescriptionAmount;

    @ApiModelProperty(value = "中药小计")
    private String summation;

    @ApiModelProperty(value = "中药每贴价格 单位：元")
    private BigDecimal prices;

    @ApiModelProperty(value = "中药开方总金额 单位：元")
    private BigDecimal prescriptionAmountF2Y;

    @ApiModelProperty(value = "处方药品 list")
    private List<MallPrescriptionDetailVO> prescriptionDetailList;
}
