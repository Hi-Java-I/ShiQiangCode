package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/5/31
 * @Description:
 */
@Data
public class EmployCoverVO extends EmployOperComVO{

    /**
     * 是否认证成功
     */
    private String certStatusStr;
    /**
     * 是否备案成功
     */
    private String recordStatusStr;
    
    /**
     * 总开单数
     */
    private String recomNumStart;
    private String recomNumEnd;

    /**
     * 付款销售单数
     */
    private String buyRecomNumStart;
    private String buyRecomNumEnd;

    /**
     * 付款销售单金额
     */
    private String buySalesStart;
    private String buySalesEnd;

    /**
     * 付款客单价
     */
    private String buyUnitSalesStart;
    private String buyUnitSalesEnd;

    /**
     * 未付款销售单
     */
    private String notBuyRecomNumStart;
    private String notBuyRecomNumEnd;

    /**
     * 未付款销售单金额
     */
    private String notBuySalesStart;
    private String notBuySalesEnd;

    /**
     * 未付款客单价
     */
    private String notBuyUnitSalesStart;
    private String notBuyUnitSalesEnd;

    /**
     * 总开单金额
     */
    private String allSalesStart;
    private String allSalesEnd;

    /**
     * 开单客单价
     */
    private String allUnitRecomSalesStart;
    private String allUnitRecomSalesEnd;

    /**
     * 咨询费总金额
     */
    private String interviewSalesStart;
    private String interviewSalesEnd;

    /**
     * 备案时间
     */
    private String recordTimeStart;
    private String recordTimeEnd;

    /**
     * 上线首单时间
     */
    private String firstOrderTimeStart;
    private String firstOrderTimeEnd;
}