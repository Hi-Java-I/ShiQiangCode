package com.naiterui.ehp.bs.cms.modules.dataCenter.service;

import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/11/11
 * @Description:
 */
public interface TimingCollectService {
    /**
     * 运营定时汇总表
     *
     * @param startDate
     * @param endDate
     */
    void operationSummary(Date startDate, Date endDate);

    /**
     * 员工销售数据汇总
     * @param startDate
     * @param endDate
     */
    void salesSummary(Date startDate, Date endDate);

    /**
     * 员工运营分析数据汇总
     */
    void operatAnalysis();
}