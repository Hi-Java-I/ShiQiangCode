package com.naiterui.ehp.bs.recommend.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class RequireMedicineStockDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("ID")
    @ExcelProperty("ID")
    private Long id;

    @ApiModelProperty("患者ucId")
    @ExcelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("医生ucId")
    @ExcelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生ucId")
    @ExcelIgnore
    private Long ucDoctorId;

    @ApiModelProperty("药品名称")
    @ExcelProperty("续方库存不足药品")
    private String medicineName;

    @ApiModelProperty("药品sku")
    @ExcelProperty("sku")
    private String skuCode;

    @ApiModelProperty("药品id")
    @ExcelIgnore
    private Long skuId;

    @ApiModelProperty("药品类型 1西药 2中药 3协定方")
    @ExcelIgnore
    private Integer medicineType;

    @ApiModelProperty("药品数据")
    @ExcelProperty("药品数据")
    private BigDecimal quantity;

    @ApiModelProperty("协定方帖数")
    @ExcelIgnore
    private Integer agreementPostsNum;

    @ApiModelProperty("续方编号")
    @ExcelProperty("续方编号")
    private Long requireId;

    @ApiModelProperty("续方申请时间")
    @ExcelProperty("续方申请时间")
    private Date applyTime;
}
