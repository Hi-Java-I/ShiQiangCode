package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorConRateDTO;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorGunnerDTO;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 茴茴客户端处方表
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/2/14
 */
@DS(DsName.ANALYSE)
public interface AdsCmsRecomStatMapper extends BaseMapper<Object> {

    List<DoctorConRateDTO> getDoctorConRate(@Param("statDate") LocalDateTime statDate, @Param("conRate") BigDecimal conRate);

    /**
     * category = 4 (查询医生)  and stat_type = 1 （统计：日） and recom_cnt > 0 (已购数 > 0)
     *
     * @param stat15daysBefore
     * @param statDate
     * @return
     */
    List<Long> getIncreaseDoctorIds(@Param("stat15daysBefore") LocalDateTime stat15daysBefore, @Param("statDate") LocalDateTime statDate);

    /**
     * category = 4 (查询医生) and stat_type = 3 （统计：月）and unit_price >= 2000 (客单价 >= 2000)
     * and stat_date = #{statDate} 被统计的数据日期 写月初1号的时间
     *
     * @param statDate
     * @return
     */
    List<DoctorGunnerDTO> getGunnerDoctorInfos(@Param("statDate") LocalDateTime statDate);
}
