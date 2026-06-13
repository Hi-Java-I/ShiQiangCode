package com.naiterui.ehp.bs.cms.modules.supervision.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.supervision.po.ConsultPO;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.BussAfterInfoReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.RecipeDetailIndicatorsReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.RecipeIndicatorsReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.RecipeVerificationIndicatorsReq;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/17
 * @Description:
 */
@DS(DsName.EHP)
public interface SqlMapper {
    /**
     * 获取问诊医生和患者信息
     * @param queryDate
     * @return
     */
    @Transactional(readOnly = true)
    List<ConsultPO> getConsultDoPa(@Param("queryDate") LocalDate queryDate);

    /**
     * 获取复诊医生和患者信息
     * @param queryDate
     * @return
     */
    @Transactional(readOnly = true)
    List<ConsultPO> getReferDoPa(@Param("queryDate") LocalDate queryDate);

    /**
     * 获取处方信息
     * @param queryDate
     * @return
     */
    @Transactional(readOnly = true)
    List<RecipeIndicatorsReq> getRecipes(@Param("queryDate") LocalDate queryDate);
    
    /**
     * 获取处方的药品信息
     * @param recomIdList
     * @return
     */
    @Transactional(readOnly = true)
    List<RecipeDetailIndicatorsReq> querySku(@Param("recomIdList") List<Long> recomIdList);

    /**
     * 获取药方核销信息
     * @param queryDate
     * @return
     */
    @Transactional(readOnly = true)
    List<RecipeVerificationIndicatorsReq> queryRecomSaleRecord(@Param("queryDate") LocalDate queryDate);
    
    /**
     * 查询需要评价的信息
     * @param queryDate
     * @return
     */
    @Transactional(readOnly = true)
    List<BussAfterInfoReq> queryBusinessInfo(@Param("queryDate") LocalDate queryDate);
}
