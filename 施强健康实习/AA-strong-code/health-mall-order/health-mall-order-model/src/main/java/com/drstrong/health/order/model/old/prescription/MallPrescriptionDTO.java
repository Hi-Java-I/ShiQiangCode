package com.drstrong.health.order.model.old.prescription;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Author zkp
 * @Date 2022/8/10 11:02
 **/
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "MallPrescriptionDTO", description = "中西药+健康辅助方统一DTO")
@Data
public class MallPrescriptionDTO implements Serializable {

    private static final long serialVersionUID = 5692970382471908323L;

    /**
     * 西药处方
     */
    public static final int WESTERN_PRESCRIPTION_TYPE = 1;

    /**
     * 中药处方
     */
    public static final int CHINESE_PRESCRIPTION_TYPE = 2;

    /**
     * 健康辅助方
     */
    public static final int HEALTH_PRESCRIPTION_TYPE = 3;


    @ApiModelProperty(value = "处方 id")
    private Long prescriptionId;

    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

    @ApiModelProperty(value = "类型:1-西药 2-中药 3-健康辅助方")
    private Integer recomType;

    @ApiModelProperty(value = "类型:0 普通处方、1 协定方")
    private Integer businessType;

    @ApiModelProperty("处方剂型:1-颗粒剂,2-丸剂")
    private Integer dosageType;

    @ApiModelProperty(value = "处方名字")
    private String prescriptionName;

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "联合处方id")
    private Long recomParentId;

    @ApiModelProperty(value = "处方状态 0-未购 1-已购")
    private Integer status;

    @ApiModelProperty(value = "0-未作废 1-已作废")
    private Integer invalid;

    @ApiModelProperty(value = "医生 id")
    private Long doctorId;

    @ApiModelProperty(value = "患者 id")
    private Long patientId;

    @ApiModelProperty(value = "医生用户中心 id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心 id")
    private Long ucPatientId;

    @ApiModelProperty(value = "帖数")
    private Integer postsNum;

    @ApiModelProperty(value = "互联网医院 id")
    private Integer agencyId;

    @ApiModelProperty(value = "开具时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty(value = "失效时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireAt;

    @ApiModelProperty(value = "协定方实例单价(分)")
    private Long agreementPrice;

    @ApiModelProperty(value = "中药处方药材信息")
    private List<MallChinesePrescriptionMedicationDTO> medicationList;

    @ApiModelProperty(value = "西药、辅助方 sku 信息")
    private List<MallPrescriptionSkuDTO> skuList;

    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel(value = "中药处方药材信息")
    @Data
    public static class MallChinesePrescriptionMedicationDTO implements Serializable {

        private static final long serialVersionUID = 4751939323797202449L;

        @ApiModelProperty(value = "处方id")
        private Long prescriptionId;

        @ApiModelProperty("药材 id")
        private Long medicineId;

        @ApiModelProperty(value = "药材名称")
        private String name;

        @ApiModelProperty("处方商品价格(分)")
        private Integer salePrice;

        @ApiModelProperty(value = "数量（此药材在本处方中开具的毫克数，未乘帖数）")
        private Integer quantity;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel(value = "西药、辅助方sku信息")
    @Data
    public static class MallPrescriptionSkuDTO implements Serializable {

        private static final long serialVersionUID = -4585329736989255142L;

        @ApiModelProperty(value = "处方id")
        private Long prescriptionId;

        @ApiModelProperty("skuId")
        private Long skuId;

        @ApiModelProperty(value = "sku 名称")
        private String name;

        @ApiModelProperty("处方商品价格(分)")
        private Integer salePrice;

        @ApiModelProperty(value = "数量")
        private Integer quantity;
    }

}
