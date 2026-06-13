package com.naiterui.ehp.bs.cms.modules.report.service;

import java.io.IOException;

/**
 * @Auther: lw
 * @Date: 2020/4/27
 * @Description:
 */

public interface RegularReportService {
    /**
     * 医生运营销售数据
     * @throws IOException
     */
    void exportDoctorOperationSalesData(String desDate) throws Exception;

    /**
     * 医生运营销售汇总数据
     * @throws IOException
     */
    void exportDoctorCollectSalesData(String desDate,Integer type) throws Exception;
    
    /**
     * 每日医生备案数据邮件
     * @throws IOException
     */
    void exportDoctorInfoData() throws Exception;

    /**
     *  回回健康每日数据汇总
     * @throws IOException
     */
    void exportRecomAndOrderDayReport(String desDate,Integer type) throws Exception;
    
    /**
     *  每周宣广中心数据
     * @throws IOException
     */
    void exportPropagandaCenterData(String desDate) throws Exception;
}