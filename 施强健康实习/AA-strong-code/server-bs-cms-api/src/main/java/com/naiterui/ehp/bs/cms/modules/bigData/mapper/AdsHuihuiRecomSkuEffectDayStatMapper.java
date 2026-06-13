package com.naiterui.ehp.bs.cms.modules.bigData.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.modules.bigData.entity.AdsHuihuiRecomSkuEffectDayStat;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.bigData.request.DataAnalyseEffectivenessRequest;
import com.naiterui.ehp.bs.cms.modules.bigData.response.RecomDiagEffectDayStatResponse;
import com.naiterui.ehp.bs.cms.modules.bigData.response.RecomSkuEffectDayStatResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 药品有效率统计表 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-09-09
 */
@DS(DsName.ANALYSE)
public interface AdsHuihuiRecomSkuEffectDayStatMapper extends BaseMapper<AdsHuihuiRecomSkuEffectDayStat> {

    List<RecomSkuEffectDayStatResponse> selectRecomSkuEffectDayStatResponsetByDataAnalyseEffectivenessRequest(@Param("request") DataAnalyseEffectivenessRequest request);

    Page<RecomSkuEffectDayStatResponse> pageRecomSkuEffectDayStatResponsetByDataAnalyseEffectivenessRequest(IPage<RecomSkuEffectDayStatResponse> page, @Param("request") DataAnalyseEffectivenessRequest request);
}
