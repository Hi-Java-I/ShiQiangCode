package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.entity.CureReserveOrder;
import com.naiterui.ehp.bs.cms.modules.oms.entity.CureServicePackOrder;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureReserveOrderVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureServicePackOrderVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author xialiang
 * @Description
 * @date Created in 19:48 2021/9/15
 */
@DS(DsName.EHP)
public interface CureReserveOrderMapper extends BaseMapper<CureReserveOrder> {
}
