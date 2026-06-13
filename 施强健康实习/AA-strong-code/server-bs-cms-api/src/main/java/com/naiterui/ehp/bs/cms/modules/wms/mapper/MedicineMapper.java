package com.naiterui.ehp.bs.cms.modules.wms.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Category;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Medicine;
import com.naiterui.ehp.bs.cms.modules.wms.vo.MedicineVO;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface MedicineMapper extends BaseMapper<Medicine> {

    @Transactional(readOnly = true)
    MedicineVO getByProductId(@Param("productId") Long productId);

    @Transactional(readOnly = true)
    List<Category> getCategoryIdListByProductId(@Param("productId") Long productId);

}
