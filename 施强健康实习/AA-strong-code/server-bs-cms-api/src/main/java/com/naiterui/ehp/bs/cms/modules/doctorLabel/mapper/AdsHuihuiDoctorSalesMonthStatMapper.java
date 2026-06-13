package com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorSalesDTO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 医生销售表
 * @author gujiadi@cnstrong.cn
 * @date 2022/2/14
 */
@DS(DsName.ANALYSE)
public interface AdsHuihuiDoctorSalesMonthStatMapper extends BaseMapper<Object> {

    List<DoctorSalesDTO> getDoctorSales(@Param("statMonth") LocalDateTime statMonth);
}
