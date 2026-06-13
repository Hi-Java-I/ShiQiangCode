package com.naiterui.ehp.bs.cms.modules.recommend.vo.excel;


import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicationRecomExcel implements Serializable {


    @ExcelProperty(value = "处方ID", index = 0)
    private Long recomId;

    @ExcelProperty(value = "处方笺编号", index = 1)
    private String serialNumber;

    @ExcelProperty(value = "处方类型", index = 2)
    private String recomTypeName;

    @ExcelProperty(value = "医生ID", index = 3)
    private Long doctorId;

    @ExcelProperty(value = "医生姓名", index = 4)
    private String doctorName;

    @ExcelProperty(value = "医生手机号", index = 5)
    private String doctorPhone;

    @ExcelProperty(value = "互联网医院", index = 6)
    private String agencyName;

    @ExcelProperty(value = "用户ID", index = 7)
    private Long patientId;

    @ExcelProperty(value = "患者姓名", index = 8)
    private String patientName;

    @ExcelProperty(value = "用户手机号", index = 9)
    private String patientPhone;

    @ExcelProperty(value = "审核药师", index = 10)
    private String pharmacistName;

    @ExcelProperty(value = "审核状态", index = 11)
    private String statusName;

    @ExcelProperty(value = "签名状态", index = 12)
    private String signStatusName;

    @ExcelProperty(value = "处方状态", index = 13)
    private String recomStatusName;

    @ExcelProperty(value = "作废状态", index = 14)
    private String invalidName;


}
