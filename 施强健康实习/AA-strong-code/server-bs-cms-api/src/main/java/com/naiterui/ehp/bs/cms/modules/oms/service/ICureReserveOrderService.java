package com.naiterui.ehp.bs.cms.modules.oms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.dto.request.HospitalAppointmentStatisticsRequest;
import com.naiterui.ehp.bs.cms.modules.oms.entity.CureReserveOrder;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureReserveOrderStatisticsVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.CureReserveOrderVO;

import java.util.List;

/**
 * @author xialiang
 * @Description
 * @date Created in 19:46 2021/9/15
 */
public interface ICureReserveOrderService extends IService<CureReserveOrder> {
    PageVO<CureReserveOrder> queryPage(NewPageParamsVO pageParamsVO, CureReserveOrderVO cureReserveOrderVO);
    CureReserveOrder detail(Long id);

    List<CureReserveOrderStatisticsVO> queryAppointRegisterstatistics(HospitalAppointmentStatisticsRequest request);
}
