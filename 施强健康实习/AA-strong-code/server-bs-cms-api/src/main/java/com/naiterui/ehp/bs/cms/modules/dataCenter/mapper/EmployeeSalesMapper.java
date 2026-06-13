package com.naiterui.ehp.bs.cms.modules.dataCenter.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.*;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.EmployeeSalesPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.RepreDoctorPO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@DS(DsName.EHP)
public interface EmployeeSalesMapper {

    /**
     * 查询大区对应医药代表
     * @param deptId
     * @return
     */
    @Transactional(readOnly = true)
    @Deprecated 
    List<RepreDoctorPO> selectRepreDoctorRelation(@Param(value="deptId") Long deptId);
    
    /**
     * 查询销售数据
     * @param ids
     * @param ew
     */
    @Transactional(readOnly = true)
    List<EmployeeSalesPO> selectEmployeeSalesPage(@Param("ids")List<Long> selectDoctorIds,@Param("dateGte") String dateGte, @Param("dateLte")String dateLte);

    /**
     * 员工销售首页
     * @param queryWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<SalesHomeDTO> selectSalesHome(@Param("dateGte") String dateGte, @Param("dateLte")String dateLte,@Param("ew")QueryWrapper<SalesHomeDTO> queryWrapper);

    /**
     * 查询大区对应医药代表
     * @param deptId
     * @return
     */
    @Transactional(readOnly = true)
    List<RepreDoctorPO> selectRepreDoctorRelationNew(@Param(value="deptId") Long deptId,@Param(value="erpId") String erpId);
    
    /**
     * 查询大区对应医药代表
     * @param ids
     * @return
     */
    @Transactional(readOnly = true)
    List<RepreDoctorPO> selectRepreDoctorRelationNewDeptIdList(@Param(value="ids") Set<Long> ids, @Param(value="erpId") String erpId);

    /**
     * 每月1日销售数据导出，医生和代表销售数据
     * @param thisMonthFirstDay
     * @param thisMonth
     * @param nextMonth
     * @param nextMonthFirstDay
     * @param type 1海南，2桐庐
     * @return
     */
    @Transactional(readOnly = true)
    List<SalesExcelExport> selectNotChangeBussinessSalesExport(@Param(value="thisMonthFirstDay") String thisMonthFirstDay,@Param(value="thisMonth") String thisMonth,@Param(value="nextMonthFirstDay") String nextMonthFirstDay,@Param(value="nextMonth") String nextMonth,@Param(value="type") Integer type);
   
    /**
     * 每月1日销售数据导出，医生销售数据
     * @param thisMonthFirstDay
     * @param thisMonth
     * @param nextMonth
     * @param nextMonthFirstDay
     * @param type 1海南，2桐庐
     * @return
     */
    @Transactional(readOnly = true)
    List<SalesExcelExport> selectChangeBussinessSalesExport(@Param(value="thisMonthFirstDay") String thisMonthFirstDay,@Param(value="thisMonth") String thisMonth,@Param(value="nextMonthFirstDay") String nextMonthFirstDay,@Param(value="nextMonth") String nextMonth,@Param(value="type") Integer type);
    
    /**
     * 每月1日销售数据导出，代表销售数据
     * @param thisMonthFirstDay
     * @param thisMonth
     * @param nextMonth
     * @param nextMonthFirstDay
     * @param type 1海南，2桐庐
     * @return
     */
    @Transactional(readOnly = true)
    List<SalesExcelExport> selectChangeBussinessTiledSalesExport(@Param(value="thisMonthFirstDay") String thisMonthFirstDay,@Param(value="thisMonth") String thisMonth,@Param(value="nextMonthFirstDay") String nextMonthFirstDay,@Param(value="nextMonth") String nextMonth,@Param(value="type") Integer type);
    
    /**
     * 每月1日销售数据导出, 人力所需数据
     * @param thisMonthFirstDay
     * @param thisMonth
     * @param nextMonth
     * @param nextMonthFirstDay
     * @return
     */
    @Transactional(readOnly = true)
    List<ManpowerSalesExport> selectManpowerSalesExport(@Param(value="thisMonthFirstDay") String thisMonthFirstDay, @Param(value="thisMonth") String thisMonth, @Param(value="nextMonthFirstDay") String nextMonthFirstDay,@Param(value="nextMonth") String nextMonth);
    
    /**
     * 每月1日销售数据导出, ERP所需数据
     * @param thisMonthFirstDay
     * @param thisMonth
     * @param nextMonth
     * @param nextMonthFirstDay
     * @return
     */
    @Transactional(readOnly = true)
    List<ERPSalesExport> selectERPSalesExport(@Param(value="thisMonthFirstDay") String thisMonthFirstDay, @Param(value="thisMonth") String thisMonth, @Param(value="nextMonthFirstDay") String nextMonthFirstDay,@Param(value="nextMonth") String nextMonth);


    @Transactional(readOnly = true)
    List<DoctorBankCardExcelExport> selectDoctorBankCardExport();

}
