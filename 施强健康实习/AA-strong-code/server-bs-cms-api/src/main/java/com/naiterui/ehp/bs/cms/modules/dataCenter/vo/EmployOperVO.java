package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import lombok.Data;
import lombok.ToString;

/**
 * @Auther: lw
 * @Date: 2020/5/31
 * @Description:
 */
@Data
@ToString
public class EmployOperVO extends EmployOperComVO{
    
    /**
     * 问诊量
     */
    private String interviewNumStart;
    private String interviewNumEnd;
    /**
     * 复诊量
     */
    private String referNumStart;
    private String referNumEnd;
    
    /**
     * 员工开单数
     */
    private String recomNumStart;
    private String recomNumEnd;
    
    /**
     * 付款销售单数
     */
    private String buyRecomNumStart;
    private String buyRecomNumEnd;
    
    /**
     * 员工总销售额
     */
    private String salesStart;
    private String salesEnd;
    
    /**
     * 总咨询费
     */
    private String interviewSalesStart;
    private String interviewSalesEnd;

}