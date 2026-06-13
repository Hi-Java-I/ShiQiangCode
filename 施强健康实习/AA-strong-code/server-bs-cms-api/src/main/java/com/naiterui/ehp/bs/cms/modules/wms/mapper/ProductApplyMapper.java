package com.naiterui.ehp.bs.cms.modules.wms.mapper;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.ProductApply;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductApplyVO;

@DS(DsName.EHP)
public interface ProductApplyMapper extends BaseMapper<ProductApply> {

    IPage<ProductApplyVO> getPage(@Param("page") IPage<OrderVO> page, @Param("ew") QueryWrapper<ProductApplyVO> entityWrapper);

	int updateStatusById(@Param("applyId") Long applyId, @Param("status") Integer status);

	int updateStatusAndRemarkById(@Param("applyId") Long applyId, @Param("status") Integer status, 
			@Param("checkRemark") String checkRemark);

}
