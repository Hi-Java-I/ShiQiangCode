package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/6/14
 * @Description: 向互联网医院监管平台推送医院允许开单的在线处方药品目录信息
 */
@Data
public class DrugCategoryReq extends BaseVO {
    private static final long serialVersionUID = 1839658931882229685L;
    @NotNull
    private String platDrugCode;
    private String platDrugName;
    @NotNull
    private String hospDrugCode;
    @NotNull
    private String hospDrugName;
    private String hospTradeName;
    private String hospDrugAlias;
    @NotNull
    private String hospDrugPacking;
    @NotNull
    private String hospDrugManuf;
    @NotNull
    private String useFlag = "1";
    @NotNull
    private String drugClass;
    private Date updateTime = new Date();
    private Date createTime;
    private Date lastModify;
    private String checkRes;
    private String warn;
    private String error;
    private BigDecimal drugPrice;
}