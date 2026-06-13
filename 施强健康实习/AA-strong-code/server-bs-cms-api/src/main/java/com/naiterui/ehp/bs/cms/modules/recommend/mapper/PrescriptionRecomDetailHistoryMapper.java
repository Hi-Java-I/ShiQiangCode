package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecomDetailHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
* 处方推荐明细修改历史记录表
*
* @author zzw
* @date 2021-11-02 15:36:52
*/
@Mapper
@DS(DsName.EHP)
public interface PrescriptionRecomDetailHistoryMapper extends BaseMapper<PrescriptionRecomDetailHistory>{

    void insertBatch(@Param("list") List<PrescriptionRecomDetailHistory> list);

    @Transactional(readOnly = true)
    List<PrescriptionRecomDetailHistory> selectByRecomIdAndHistoryId(@Param("recomId") Long recomId,@Param("historyId") Long historyId);
}