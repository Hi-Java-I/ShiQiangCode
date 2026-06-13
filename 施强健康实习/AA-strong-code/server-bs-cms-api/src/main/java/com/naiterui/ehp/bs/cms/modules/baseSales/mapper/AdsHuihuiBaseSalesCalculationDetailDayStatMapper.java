package com.naiterui.ehp.bs.cms.modules.baseSales.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.baseSales.dto.QueryEventTimeDTO;
import com.naiterui.ehp.bs.cms.modules.baseSales.entity.AdsHuihuiBaseSalesCalculationDetailDayStatEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 基础销售额变动明细表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2023-02-13
 */
@DS(DsName.ANALYSE)
public interface AdsHuihuiBaseSalesCalculationDetailDayStatMapper extends BaseMapper<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> {

    List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> selectPersonalEventTime(@Param("dto") QueryEventTimeDTO dto);

    List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> selectLeaderEventTime(@Param("dto") QueryEventTimeDTO dto);

    Page<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> selectPersonalDetailPage(@Param("page") IPage<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> page, @Param("dto") QueryEventTimeDTO dto);

    List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> selectPersonalDetailList(@Param("dto") QueryEventTimeDTO dto);

    Page<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> selectLeaderDetailPage(@Param("page") IPage<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> page, @Param("dto") QueryEventTimeDTO dto);

    List<AdsHuihuiBaseSalesCalculationDetailDayStatEntity> selectLeaderDetailList(@Param("dto") QueryEventTimeDTO dto);

}
