package com.naiterui.ehp.bs.patient.rpc.im;

import java.util.Map;

import com.naiterui.ehp.bp.support.exception.BusinessException;

/**
 * 会话相关远程调用
 * @author Amber
 * @since 1.0.0
 */
public interface IConsultSessionRemoter {
    /**
     * 指定医生和患者之间是否有进行中的会话
     * IConsultSessionRemoter.isalive()
     * @Author Amber
     * @Date 2018年1月16日
     * @since 1.0.0
     * @param patientId
     * @param doctorIds
     * @return
     */
    Map<Long, Boolean> aliveMap(Long patientId, Long... doctorIds) throws BusinessException;
}
