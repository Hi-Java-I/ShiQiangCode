package com.naiterui.ehp.bs.cms.modules.bigData.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.bigData.entity.AdsHuihuiRecomEffectDayStatExtra;

/**
 * <p>
 * 推荐处方有效率统计表 Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2023-09-14
 */
@DS(DsName.ANALYSE)
public interface AdsHuihuiRecomEffectDayStatExtraMapper extends BaseMapper<AdsHuihuiRecomEffectDayStatExtra> {

}
