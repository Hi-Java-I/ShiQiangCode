package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.recommend.bo.RecomSignStatusBO;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.MedicationRecomInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@DS(DsName.EHP)
public interface MedicationRecomInfoMapper extends BaseMapper<MedicationRecomInfo> {

    /**
     * 处方发送状态、签名状态
     * @param ids
     * @return
     */
    List<RecomSignStatusBO> getRecomSingStatusByIds(@Param("ids") List<Long> ids);
}
