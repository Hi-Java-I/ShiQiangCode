package com.naiterui.ehp.bs.cms.modules.dataCenter.service;

import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationAnalysisPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationAnalysisSumPO;

import java.util.List;
import java.util.Map;

/**
 * @Auther: lw
 * @Date: 2020/5/23
 * @Description:
 */
public interface OperAnalysisService {


    /**
     * 查询日常数据
     * @param dateGte
     */
    List<OperationAnalysisPO> queryDailyPage(String dateGte);

    /**
     * 查询日均数据
     */
    List<OperationAnalysisPO> queryAvgDailyPage();

    /**
     * 查询汇总数据
     */
    OperationAnalysisSumPO querySumPage();

    /**
     * 查询客单价数据
     */
    Map<String, Map<String, Integer>> queryMedicaPage();
 }
