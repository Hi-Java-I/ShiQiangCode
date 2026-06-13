package com.naiterui.ehp.bs.cms.modules.bigData.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * @author liping
 * @since 2022/7/4
 */
@DS(DsName.ANALYSE)
public interface AdsHuihuiServiceDoctorPatientBdDayStatMapper extends BaseMapper<Object> {

    /**
     * 获取医助服务次数
     *
     * @param ucDoctorId 医生用户中心id
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @return {@link Integer}
     */
    Integer getDoctorAssistantServiceCnt(@Param("ucDoctorId") Long ucDoctorId, @Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 获取医助服务人次（患者去重）
     *
     * @param ucDoctorId 医生用户中心id
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @return {@link Integer}
     */
    Integer getDoctorAssistantServicePeopleCnt(@Param("ucDoctorId") Long ucDoctorId, @Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 获取医生月销售积分
     *
     * @param doctorId 医生非用户中心id
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @return {@link Long}
     */
    Long getDoctorMonthSaleScore(@Param("doctorId") Long doctorId, @Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 该医生患者的服务次数
     */
    Integer getCurrentDateTotalServiceTimesByUcDoctorIdAndUcPatientId(@Param("ucDoctorId") Long ucDoctorId,
                                                                      @Param("ucPatientId") Long ucPatientId);
}
