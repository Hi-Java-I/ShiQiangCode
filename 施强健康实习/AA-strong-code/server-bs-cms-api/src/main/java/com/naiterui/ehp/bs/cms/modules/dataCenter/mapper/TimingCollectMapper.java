package com.naiterui.ehp.bs.cms.modules.dataCenter.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bp.bo.assistant.DoctorSalesDeptInterCollectBO;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationAnalysisPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationSummaryPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.SalesSummaryPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/11
 * @Description:
 */
@DS(DsName.EHP)
public interface TimingCollectMapper {
    
    /**
     * 运营每日汇总数据
     * @param date
     */
    @Transactional(readOnly = true)
    List<OperationSummaryPO> operationSummary(@Param("date") LocalDate date);

    /**
     * 运营分析初次汇总数据
     */
    @Transactional(readOnly = true)
    List<OperationAnalysisPO> operationAnalysis();

    /**
     * 运营分析每日汇总数据
     * @param date
     */
    @Transactional(readOnly = true)
    List<OperationAnalysisPO> operationAnalysisDaliy(@Param("date") LocalDate date);

    /**
     * 插入OperationsCollect
     * @param ospList
     */
    void insertOrUpdateOperationsCollect(@Param("ospList") List<OperationSummaryPO> ospList);

    /**
     * 插入OperationsCollect
     * @param ospList
     */
    void insertOperationsCollect(@Param("ospList") List<OperationSummaryPO> ospList);
    /**
     * 删除OperationsCollect
     * @param collectDate
     */
    void deleteOperatAnalysis(@Param("collectDate") LocalDate collectDate);
    /**
     * 插入OperationsCollect
     * @param ospList
     */
    void insertOperatAnalysisCollect(@Param("ospList") List<OperationAnalysisPO> ospList);

    /**
     *  查询运营指定日期数据
     * @return
     */
    @Transactional(readOnly = true)
    Integer selectOperationAnalysis();

    /**
     * 更新OperationsCollect
     * @param ospList
     */
    void updateOperationsCollect(@Param("ospList") List<OperationSummaryPO> ospList);

    /**
     * 日期和部门查询指定数据
     * @param startDate
     * @param endDate
     * @return
     */
    @Transactional(readOnly = true)
    List<DoctorSalesDeptInterCollectBO> selectDataByDateAndDept(@Param("startDate") String startDate, @Param("endDate") String endDate, @Param("deptIdSet") Set<Long> deptIdSet);


    /**
     * 日期和erpId查询指定数据
     * @param startDate
     * @param endDate
     * @param erpIdSet
     * @return
     */
    @Transactional(readOnly = true)
    List<DoctorSalesDeptInterCollectBO> selectDataByDateAndErp(@Param("startDate") String startDate, @Param("endDate") String endDate, @Param("erpIdSet") Set<String> erpIdSet, @Param("deptIdSet") Set<Long> deptIdSet);

    /**
     *  查询运营指定日期数据
     * @param date
     * @return
     */
    @Transactional(readOnly = true)
    List<OperationSummaryPO> selectOperationsDataByDate(@Param("date") LocalDate date);

    /**
     *  查询销售指定日期数据
     * @param date
     * @return
     */
    @Transactional(readOnly = true)
    List<SalesSummaryPO> selectSalesDataByDate(@Param("date") LocalDate date);

    /**
     * 销售每日汇总数据
     * @param date
     */
    @Transactional(readOnly = true)
    List<SalesSummaryPO> salesSummary(@Param("date") LocalDate date);

    /**
     * 员工销售插入或更新数据
     */
    void insertSalesCollect(@Param("ospList") List<SalesSummaryPO> ospList);
    
    /**
     * 插入SalesSummaryCollect
     * @param ospList
     */
    void insertOrUpdateSalesSummary(@Param("ospList") List<SalesSummaryPO> ospList);

    /**
     * 更新SalesCollect
     * @param ospList
     */
    void updateSalesCollect(@Param("ospList") List<SalesSummaryPO> ospList);

    /**
     * 运营汇总数据更新代表没有部门数据
     */
    void updateOperationsDeptIdByErpId(@Param("departmentId") Long departmentId, @Param("erpId") String erpId);
  
    /**
     * 销售汇总数据更新代表没有部门数据
     */
    void updateEmployeeDeptIdByErpId(@Param("departmentId") Long departmentId, @Param("erpId") String erpId);
}
