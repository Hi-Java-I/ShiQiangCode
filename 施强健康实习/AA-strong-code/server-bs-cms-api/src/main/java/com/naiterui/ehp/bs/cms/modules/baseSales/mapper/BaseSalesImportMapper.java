package com.naiterui.ehp.bs.cms.modules.baseSales.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.baseSales.entity.BaseSalesImportEntity;
import com.naiterui.ehp.bs.cms.modules.baseSales.vo.CheckBaseSalesVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author liping
 * @since 2023/2/7
 */
@DS(DsName.MANAGEMENT)
public interface BaseSalesImportMapper extends BaseMapper<BaseSalesImportEntity> {

    void insertImportList(@Param("importList") List<CheckBaseSalesVO> importList);

    List<CheckBaseSalesVO> getImportList(@Param("excelBatchId") String excelBatchId);

    void updateImportResult(@Param("operateList") List<CheckBaseSalesVO> operateList);

    //todo
    List<CheckBaseSalesVO> getReturnList(@Param("excelBatchId") String excelBatchId);

}
