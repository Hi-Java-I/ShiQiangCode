package com.naiterui.ehp.bs.cms.modules.dataCenter.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployConverExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployDailyExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployOperExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.OperHomeDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.CurrentPeriodOrderPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationAnalysisPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationAnalysisSumPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployCoverVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperDailyVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperHomeVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/5/23
 * @Description:
 */
@DS(DsName.EHP)
public interface EmployOperMapper {
    /**
     * 员工运营日常数据
     * @param dateGte
     * @param dateLte
     * @param queryWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<EmployDailyExcelDTO> selectOperDailPage(@Param("dateGte") String dateGte, @Param("dateLte")String dateLte, @Param("ids") List<Long> ids, @Param("ew")QueryWrapper<EmployOperDailyVO> queryWrapper);

    /**
     * 员工运营分析日常按日数据
     * @return
     */
    @Transactional(readOnly = true)
    List<OperationAnalysisPO> selectOperAnalysisDay();

    /**
     * 员工运营分析日常按月数据
     * @return
     */
    @Transactional(readOnly = true)
    List<OperationAnalysisPO> selectOperAnalysisMonth();

    /**
     * 员工运营分析日均按月数据
     * @return
     */
    @Transactional(readOnly = true)
    List<OperationAnalysisPO> selectOperAnalysisAvg();

    /**
     * 员工运营分析汇总数据
     * @return
     */
    @Transactional(readOnly = true)
    OperationAnalysisSumPO selectOperAnalysisSum();

    /**
     * 西药客单价数据
     * @return
     */
    @Transactional(readOnly = true)
    List<String> selectWestMedicaPrice();

    /**
     * 中药客单价数据
     * @return
     */
    @Transactional(readOnly = true)
    List<String> selectChinaMedicaPrice();

    /**
     * 员工运营数据
     * @param dateGte
     * @param dateLte
     * @param queryWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<EmployOperExcelDTO> selectOperPage(@Param("dateGte") String dateGte, @Param("dateLte")String dateLte, @Param("ids") List<Long> ids, @Param("ew")QueryWrapper<EmployOperVO> queryWrapper);

    /**
     * 查询部门转换率数据(是否注册成功,是否备案成功,总开单数,付款销售单数,付款销售单金额,付款客单价,总开单金额,开单客单价)
     * @param dateGte
     * @param dateLte
     * @param ids
     * @param queryWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<EmployConverExcelDTO> selectCoverFirstPart(@Param("dateGte") String dateGte, @Param("dateLte")String dateLte, @Param("ids") List<Long> ids, @Param("ew")QueryWrapper<EmployCoverVO> queryWrapper);

    /**
     * 查询部门转换率数据(未付款销售单,未付款销售单金额,未付款客单价,咨询费总金额,上线首单时间)
     * @param dateGte
     * @param dateLte
     * @param ids
     * @param queryWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<EmployConverExcelDTO> selectCoverSecondPart(@Param("dateGte") String dateGte, @Param("dateLte")String dateLte, @Param("ids") List<Long> ids, @Param("ew")QueryWrapper<EmployCoverVO> queryWrapper);

    /**
     * 查询运营首页数据
     * @param queryWrapper
     * @return
     */
    @Transactional(readOnly = true)
    List<OperHomeDTO> selectOperHome(@Param("dateGte") String dateGte, @Param("dateLte")String dateLte,@Param("ew")QueryWrapper<EmployOperHomeVO> queryWrapper);

    /**
     * 当期订单数据
     * @param startDate
     * @param endDate
     * @param ids
     */
    @Transactional(readOnly = true)
    List<CurrentPeriodOrderPO> selectCurrentPeriodOrder( @Param("startDate") String startDate, @Param("endDate") String endDate,  @Param("ids") List<Long> ids);
}