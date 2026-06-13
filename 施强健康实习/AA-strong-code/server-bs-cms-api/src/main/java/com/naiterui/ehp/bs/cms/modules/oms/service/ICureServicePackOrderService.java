package com.naiterui.ehp.bs.cms.modules.oms.service;

import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.CureServicePackOrder;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureReserveOrderVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureServicePackOrderVO;

/**
 * @author xialiang
 * @Description
 * @date Created in 21:02 2021/9/15
 */
public interface ICureServicePackOrderService extends IService<CureServicePackOrder> {
    PageVO<CureServicePackOrderVO> queryPage(NewPageParamsVO pageParamsVO, CureServicePackOrderVO cureServicePackOrderVO);
}
