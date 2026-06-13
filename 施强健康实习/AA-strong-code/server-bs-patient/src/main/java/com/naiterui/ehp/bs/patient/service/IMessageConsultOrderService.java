package com.naiterui.ehp.bs.patient.service;

import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.domain.DrMessageConsultOrder;
import com.naiterui.ehp.bp.support.exception.BusinessException;

import java.util.List;
import java.util.Map;

/**
 * @author: zkp
 * @Date: 2021/6/28
 */
public interface IMessageConsultOrderService {




    PageVO getList(Long patientId, Integer page, Integer num);


    void delete(Long id) throws BusinessException;

    void cancel();


    Map<Long, Integer> getStatus(Long patientId, List<Long> doctorIds);


    void saveConsultOrder(DrMessageConsultOrder drMessageConsultOrder);

    void updateConsultOrder(DrMessageConsultOrder consultOrder);

    void handleToPayConsultOrder(Long patientId, Long doctorId);


}
