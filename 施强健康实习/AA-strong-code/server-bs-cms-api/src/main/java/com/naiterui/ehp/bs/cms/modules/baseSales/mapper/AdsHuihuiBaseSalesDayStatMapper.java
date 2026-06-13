package com.naiterui.ehp.bs.cms.modules.baseSales.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.baseSales.dto.QueryBaseSalesDTO;
import com.naiterui.ehp.bs.cms.modules.baseSales.entity.AdsHuihuiBaseSalesDayStatEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.modules.baseSales.vo.BaseSalesMonthLockStatusVO;
import com.naiterui.ehp.bs.cms.modules.baseSales.vo.BaseSalesVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 基础销售额快照表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2023-02-11
 */
@DS(DsName.ANALYSE)
public interface AdsHuihuiBaseSalesDayStatMapper extends BaseMapper<AdsHuihuiBaseSalesDayStatEntity> {

    BaseSalesMonthLockStatusVO queryDateLockStatus(@Param("statType") Integer statType, @Param("statDate") String statDate);

    Page<BaseSalesVO> selectPersonalBaseSalesPage(@Param("page") IPage<BaseSalesVO> page, @Param("dto") QueryBaseSalesDTO dto);

    List<BaseSalesVO> selectPersonalBaseSalesList(@Param("dto") QueryBaseSalesDTO dto);

    Page<BaseSalesVO> selectLeaderBaseSalesPage(@Param("page") IPage<BaseSalesVO> page, @Param("dto") QueryBaseSalesDTO dto);

    List<BaseSalesVO> selectLeaderBaseSalesList(@Param("dto") QueryBaseSalesDTO dto);

}
