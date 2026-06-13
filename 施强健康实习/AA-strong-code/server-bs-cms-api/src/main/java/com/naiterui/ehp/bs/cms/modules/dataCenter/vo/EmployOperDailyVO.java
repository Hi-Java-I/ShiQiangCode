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
public class EmployOperDailyVO extends EmployOperComVO{
    
    /**
     * 新增绑定客户数开始
     */
    private String newBindNumStart;
    private String newBindNumEnd;
    /**
     * 销售单数开始
     */
    private String recomNumStart;
    private String recomNumEnd;
    
    /**
     * 付款销售单数
     */
    private String buyRecomNumStart;
    private String buyRecomNumEnd;
    
    /**
     * 总绑定客户数
     */
    private String allPatientNumStart;
    private String allPatientNumEnd;

    /**
     * 是否认证
     */
    private String certStatusStr;
}