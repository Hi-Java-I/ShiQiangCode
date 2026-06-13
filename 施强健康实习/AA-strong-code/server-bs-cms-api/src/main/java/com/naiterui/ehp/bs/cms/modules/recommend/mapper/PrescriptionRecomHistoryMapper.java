package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecomHistory;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Medicine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
* 处方推荐修改历史记录表
*
* @author zzw
* @date 2021-11-02 15:35:19
*/
@Mapper
@DS(DsName.EHP)
public interface PrescriptionRecomHistoryMapper extends BaseMapper<PrescriptionRecomHistory>{

    @Transactional(readOnly = true)
    PrescriptionRecomHistory getByRecomId(@Param("recomId") Long recomId);

    @Transactional(readOnly = true)
    Page<PrescriptionRecomHistory> selectPrescriptionRecomHistoryList(@Param("page") IPage<PrescriptionRecomHistory> page, @Param("ew") Wrapper<PrescriptionRecomHistory> entityWrapper);

    @Transactional(readOnly = true)
    List<Medicine> selectAllWesternMedicineByIds(@Param("ids") List<Long> ids);
}