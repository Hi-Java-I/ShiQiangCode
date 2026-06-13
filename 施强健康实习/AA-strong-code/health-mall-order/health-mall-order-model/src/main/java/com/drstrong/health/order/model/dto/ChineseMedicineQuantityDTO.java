package com.drstrong.health.order.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName: ChineseSkuStockDTO
 * @Author:fant
 * @Description: 订单中药药材数量对象
 * @Date:Create in 21:20 2022/8/8
 * @version: V2.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseMedicineQuantityDTO implements Serializable {

    private static final long serialVersionUID = 4600055014664171655L;

    @ApiModelProperty("药材 id")
    private Long medicineId;

    @ApiModelProperty("药材名称")
    private String medicineName;

    @ApiModelProperty(value = "帖数")
    private Integer postsNum;

    @ApiModelProperty(value = "数量（此药材在本处方中开具的毫克数，未乘帖数）")
    private Integer quantity;

    @ApiModelProperty("供应商 id")
    private String supplierId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    private String prescriptionName;

    private Integer hide;

    public ChineseMedicineQuantityDTO() {

    }

    public ChineseMedicineQuantityDTO(Long medicineId, String medicineName, Integer postsNum, Integer quantity, String supplierId, Long doctorId, String prescriptionName, Integer hide) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.postsNum = postsNum;
        this.quantity = quantity;
        this.supplierId = supplierId;
        this.doctorId = doctorId;
        this.prescriptionName = prescriptionName;
        this.hide = hide;
    }

    public ChineseMedicineQuantityDTO(Long medicineId, String medicineName, Integer postsNum, Integer quantity, String supplierId, Long doctorId) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.postsNum = postsNum;
        this.quantity = quantity;
        this.supplierId = supplierId;
        this.doctorId = doctorId;
    }
}
