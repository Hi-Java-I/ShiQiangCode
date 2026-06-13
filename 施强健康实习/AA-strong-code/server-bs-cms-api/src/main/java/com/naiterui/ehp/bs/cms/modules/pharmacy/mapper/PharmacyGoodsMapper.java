package com.naiterui.ehp.bs.cms.modules.pharmacy.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.PharmacyGoods;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyGoodsExcelVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyGoodsVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface PharmacyGoodsMapper extends BaseMapper<PharmacyGoods> {
    @Transactional(readOnly = true)
    Page<PharmacyGoodsVO> queryPage(@Param("page") IPage<PharmacyGoodsVO> page, @Param("pharmacyId") Long pharmacyId,
                                    @Param("goodsId") String goodsId,@Param("status") Integer status,
                                     @Param("ew") QueryWrapper<PharmacyGoodsVO> entityWrapper);

    @Transactional(readOnly = true)
    List<PharmacyGoodsExcelVO> exportList(@Param("pharmacyId") Long pharmacyId,
                                          @Param("goodsId") String goodsId, @Param("status") Integer status,
                                          @Param("ew") QueryWrapper<PharmacyGoodsVO> entityWrapper);

}
