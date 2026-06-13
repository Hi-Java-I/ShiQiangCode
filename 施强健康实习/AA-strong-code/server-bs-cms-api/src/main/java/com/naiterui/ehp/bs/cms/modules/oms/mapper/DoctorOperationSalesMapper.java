package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.report.po.DailySalesPO;
import com.naiterui.ehp.bs.cms.modules.report.po.PropagandaCentePO;
import com.naiterui.ehp.bs.cms.modules.report.vo.RecordDoctorInfoVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.collect.CollectVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.BussinessDoctorExcelVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.DoctorInfoExcelVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularDailyDayDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularDailyMonthDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularDaySalesVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularMonthSalesVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularSkuDayDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularSkuMonthDataVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/4/27
 * @Description:
 */
@DS(DsName.EHP)
public interface DoctorOperationSalesMapper {

    /**
     * 获取所有已经备案的医生
     */
    @Transactional(readOnly = true)
    List<DoctorInfoExcelVO> getRecordDoctorList();

    /**
     * 查询医药代表和医生关系
     * @return
     */
    @Transactional(readOnly = true)
    List<BussinessDoctorExcelVO> getBussinessDoctorRelation();

    /**
     * 获取医生销售日数据
     * @param dailySalesPO
     * @return
     */
    @Transactional(readOnly = true)
    List<RegularDaySalesVO> getRegularDaySalesVO(DailySalesPO dailySalesPO);
    
    /**
     * 获取医生销售月数据
     * @param day
     * @return
     */
    @Transactional(readOnly = true)
    List<RegularMonthSalesVO> getRegularMonthSalesVO(@Param("month") String month);

    /**
     * 医生日运营数据日常数据
     * @param day
     * @return
     */
    @Transactional(readOnly = true)
    List<RegularDailyDayDataVO> getRegularDailyDayDataVO(@Param("day") String day);
    
    /**
     * 医生日运营数据运营数据
     * @param day
     * @return
     */
    @Transactional(readOnly = true)
    List<RegularDailyDayDataVO> getRegularDayOperationDataVO(@Param("day") String day);
    
    /**
     * 医生日运营数据转换率
     * @param day
     * @return
     */
    @Transactional(readOnly = true)
    List<RegularDailyDayDataVO> getDoctorDayConver(@Param("day") String day);
    
    /**
     * 医生日运营数据转换率未购买处方数据
     * @param day
     * @return
     */
    @Transactional(readOnly = true)
    List<RegularDailyDayDataVO> getDoctorDayNotBuy(@Param("day") String day);

    /**
     * 医生月运营数据日常数据
     * @param month
     * @return
     */
    @Transactional(readOnly = true)
    List<RegularDailyMonthDataVO> getRegularDailyMonthDataVO(@Param("month") String month);
    
    /**
     * 医生月运营数据运营数据
     * @param month
     * @return
     */
    @Transactional(readOnly = true)
    List<RegularDailyMonthDataVO> getRegularMonthOperationDataVO(@Param("month") String month);
    
    /**
     * 药品日销售数据
     * @param month
     * @return
     */
    @Transactional(readOnly = true)
    List<RegularSkuDayDataVO> getRegularSkuDayDataVO(@Param("day") String day);
    /**
     * 药品月销售数据
     * @param month
     * @return
     */
    @Transactional(readOnly = true)
    List<RegularSkuMonthDataVO> getRegularSkuMonthDataVO(@Param("month") String month);
    
    @Transactional(readOnly = true)
    List<CollectVO> selectCollectData(@Param("day") String day, @Param("month") String month);

    /**
     * 所有备案通过医生
     * @return
     */
    @Transactional(readOnly = true)
    List<RecordDoctorInfoVO> exportDoctorInfoData();

    /**
     * 每周宣广中心数据(Excel中大区汇总数据)
     * @param lastWeekMonday
     * @param lastWeekSunday
     * @return
     */
    @Transactional(readOnly = true)
    List<PropagandaCentePO> exportPropagandaCenterSummaryData(@Param("lastWeekMonday") String lastWeekMonday, @Param("lastWeekSunday") String lastWeekSunday);
    
    /**
     * 每周宣广中心数据(Excel中大区分数据)
     * @param lastWeekMonday
     * @param lastWeekSunday
     * @return
     */
    @Transactional(readOnly = true)
    List<PropagandaCentePO> exportPropagandaCenterData(@Param("lastWeekMonday") String lastWeekMonday, @Param("lastWeekSunday") String lastWeekSunday);
}