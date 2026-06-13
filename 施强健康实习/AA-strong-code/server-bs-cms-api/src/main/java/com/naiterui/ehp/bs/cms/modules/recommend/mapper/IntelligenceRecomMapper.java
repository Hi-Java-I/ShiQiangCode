package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.recommend.request.IntelligenceRecomRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.IntelligenceRecomVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@DS(DsName.ANALYSE)
public interface IntelligenceRecomMapper {

    List<IntelligenceRecomVO> queryIntelligenceRecomList(@Param("request") IntelligenceRecomRequest request);

}
