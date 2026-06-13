package com.naiterui.ehp.bs.cms.modules.dataCenter.mapper;



import com.baomidou.dynamic.datasource.annotation.DS;

import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.DrTeamVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;


@Mapper
@DS(DsName.ANALYSE)
public interface DataAnalyMapper  {


    /**
     * 开团后患者数
     * @return
     * @param createdAt
     * @param doctorId
     * @param monthFirstDay
     * @param type
     */
    Integer selectPatientCount(@Param("date") Date createdAt, @Param("doctorId") Long doctorId, @Param("monthFirstDay") String monthFirstDay, @Param("type")Integer type);





    /**
     * 开团后咨询数
     * @return
     * @param createdAt
     * @param doctorId
     * @param monthFirstDay
     * @param type
     */
    Integer selectIterviewCount(@Param("date") Date createdAt, @Param("doctorId") Long doctorId, @Param("monthFirstDay") String monthFirstDay, @Param("type")Integer type);


    /**
     * 开团后处方数
     * @return
     */
    DrTeamVO selectRecommendCount(@Param("doctorId") Long doctorId, @Param("date")Date changedAt);


    /**
     * 查询销售额度
     * @param startDate
     * @param endDate
     * @param id
     * @param changedAt
     * @return
     */
    BigDecimal selectSales(@Param("startDate") String startDate, @Param("endDate") String endDate, @Param("doctorId")Long id, @Param("date") Date changedAt);
}
