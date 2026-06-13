package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/6/14
 * @Description:
 */
@Data
public class RecipeVerificationIndicatorsReq extends BaseVO {
    private static final long serialVersionUID = 7206209927295683115L;

    private String hosCode;
    private String hosName;
    @NotNull
    private String bussID;
    @NotNull
    private String recipeUniqueID;
    @NotNull
    private String recipeID;
    @NotNull
    private String deliveryType;
    private Date verificationTime;
    private String deliveryFirm;
    private String deliveryPeople;
    private Date deliverySTDate;
    private Date deliveryENDDate;
    private String deliveryFee;
    private Double totalFee;
    private String isPay;
    private String tradeNo;
    private Date updateTime = new Date();
}