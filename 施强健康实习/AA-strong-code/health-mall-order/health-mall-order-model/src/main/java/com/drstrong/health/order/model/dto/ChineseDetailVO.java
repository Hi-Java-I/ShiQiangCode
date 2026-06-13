package com.drstrong.health.order.model.dto;

import com.drstrong.health.order.model.old.order.MedicineDetail;
import com.drstrong.health.order.utils.NumberUtils;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * @Auther: zkp
 * @Date: 2021/7/12
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "中药处方结算页详情")
public class ChineseDetailVO {

    @ApiModelProperty(value = "处方id")
    private Long prescriptionId;

    @ApiModelProperty(value = "处方id")
    private String prescriptionSn;

    @ApiModelProperty(value = "处方Sn")
    private String recommendSn;

    @ApiModelProperty(value = "订单类型 1-西药订单 2-中药订单 21-协定方订单")
    private Integer orderType;

    @ApiModelProperty(value = "处方名称")
    private String prescriptionName;

    @ApiModelProperty("供应商 id")
    private Long supplierId;

    @ApiModelProperty(value = "单处方中药总价格(分)")
    private BigDecimal price;

    @ApiModelProperty(value = "单处方中药总价格（元）")
    private String yuanPrice;

    private Integer postNum;

    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetail> medicineDetails;

    @ApiModelProperty(value = "备份药品详情")
    private List<MedicineDetail> backUpMedicineDetails;
    @ApiModelProperty(value = "此处方：未上架不可下单的药品", hidden = true)
    private Set<ChineseMedicineQuantityDTO> canNotUpMedicineList;

    @ApiModelProperty(value = "此处方：没有库存的药品", hidden = true)
    private Set<ChineseMedicineQuantityDTO> notStockMedicineList;

    @ApiModelProperty(value = "是否存在下架的商品:true存在下架，false不存在下架", hidden = true)
    private Boolean hasCanNotUp;

    @ApiModelProperty(value = "此处方：是否没有库存不足的药品", hidden = true)
    private Boolean isCanStock;

    @ApiModelProperty(value = "此处方：是否可以下单", hidden = true)
    private Boolean isCanOrder;

    private Long doctorId;

    public String getYuanPrice() {
        return NumberUtils.bigDecimalCentsToYuanBigDecimal(this.price).toString();
    }


    public List<MedicineDetail> getMedicineDetails() {
        return medicineDetails;
    }
}
