package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DrTeamVO implements Serializable {



    @ColumnWidth(20)
    @ExcelProperty(value = "医生id", index = 0)
    private Long id;
    /**
     * 医生名
     */
/*
    @ColumnWidth(20)
    @ExcelProperty(value = "医生名", index = 1)
    private Long doctorName;

    *//**
     * 现任BD名
     *//*
    @ColumnWidth(20)
    @ExcelProperty(value = "现任BD名", index = 2)
    private String BDName;

    *//**
     * 现任BD所在大区
     *//*
    @ColumnWidth(20)
    @ExcelProperty(value = "现任BD档案号", index = 3)
    private Integer BDFile;


    *//**
     * 团队人数
     *//*
    @ColumnWidth(20)
    @ExcelProperty(value = "团队人数", index = 4)
    private String teamCount;*/

    /**
     * 处方数*/

    @ColumnWidth(30)
    @ExcelProperty(value = "处方数", index = 1)
    private Integer recommendCount;


    /**
     *  已购处方数
     */

    @ColumnWidth(30)
    @ExcelProperty(value = "数", index = 2)
    private Integer BugCount;

    /**
     * 11.1-11.21销售额*/

    @ExcelProperty(value = "11.1-11.21销售额", index = 3)
    @ColumnWidth(20)
    private BigDecimal sales;










}
