package com.drstrong.health.datasync.dao.mybatis.mall.product;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 西/成药品库 Mapper 接口
 * </p>
 *
 * @author zzw
 * @since 2023-06-07
 */
@Mapper
@DS(DsName.MALL_PRODUCT)
public interface WesternMedicineMapper extends BaseMapper<WesternMedicineEntity> {

    void updateBackstageCategoryId(@Param("medicineCodeList") List<String> medicineCodeList, @Param("backstageCategoryId") Long backstageCategoryId);

}


