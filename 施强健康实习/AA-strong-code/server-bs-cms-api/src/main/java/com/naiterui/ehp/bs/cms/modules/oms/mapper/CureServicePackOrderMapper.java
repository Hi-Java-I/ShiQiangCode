package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.entity.CureServicePackOrder;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureServicePackOrderVO;
import org.apache.ibatis.annotations.Param;

/**
 * @author xialiang
 * @Description
 * @date Created in 21:05 2021/9/15
 */
@DS(DsName.EHP)
public interface CureServicePackOrderMapper extends BaseMapper<CureServicePackOrder> {
    IPage<CureServicePackOrderVO> getPage(@Param("page") IPage<CureServicePackOrderVO> page, @Param("ew") Wrapper<CureServicePackOrderVO> wrapper);
}
