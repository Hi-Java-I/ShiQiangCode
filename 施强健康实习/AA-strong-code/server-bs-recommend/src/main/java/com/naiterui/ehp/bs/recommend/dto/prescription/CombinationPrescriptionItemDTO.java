package com.naiterui.ehp.bs.recommend.dto.prescription;

import com.drstrong.health.common.vo.combination.CombinationUsageDosageVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Author Zan
 * @Create 2025/7/28 11:21
 * @ClassName: CombinationPrescriptionItemDTO
 * @Description : 推荐方药品DTO
 */
@Data
@ApiModel("推荐方药品DTO")
public class CombinationPrescriptionItemDTO {

    @ApiModelProperty("skuCode / prescriptionSn")
    private String medicineCode;

    @ApiModelProperty("药品类型，参照ProductTypeEnum")
    private Integer medicineType;

    @ApiModelProperty("药品数量")
    private Integer medicineNum;

    @ApiModelProperty("药品名称")
    private String medicineName;

    @ApiModelProperty("业务来源type")
    private Integer businessType;

    @ApiModelProperty("业务来源code")
    private String businessCode;

    @ApiModelProperty("业务数量（例如推荐处方几份）")
    private BigDecimal businessNum;

    @ApiModelProperty("用法用量")
    private CombinationUsageDosageVO usageDosage;

    public CombinationPrescriptionItemDTO(String medicineCode, Integer medicineType, Integer medicineNum, String medicineName) {
        this.medicineCode = medicineCode;
        this.medicineType = medicineType;
        this.medicineNum = medicineNum;
        this.medicineName = medicineName;
    }

    public CombinationPrescriptionItemDTO(String medicineCode, Integer medicineType, Integer medicineNum, String medicineName, Integer businessType, String businessCode, BigDecimal businessNum) {
        this.medicineCode = medicineCode;
        this.medicineType = medicineType;
        this.medicineNum = medicineNum;
        this.medicineName = medicineName;
        this.businessType = businessType;
        this.businessCode = businessCode;
        this.businessNum = businessNum;
    }

    public CombinationPrescriptionItemDTO() {
    }
}
