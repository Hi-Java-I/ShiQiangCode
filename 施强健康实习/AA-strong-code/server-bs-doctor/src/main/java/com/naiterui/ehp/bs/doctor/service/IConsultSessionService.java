package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.vo.SessionParamVO;

import java.util.Map;

public interface IConsultSessionService {

    /**
     * IM聊天创建会话
     * IConsultSessionService.addNewSession()

     * @Date 2016年1月15日
     * @since 2.0.0
     * @param paramVO
     * @return
     * @throws BusinessException
     */
    Map<String, Object> addNewSession(SessionParamVO paramVO) throws BusinessException;

    /**
     * IM医生主动结束咨询会话+超时自动结束会话
     * IConsultSessionService.updateSessionForClose()

     * @Date 2016年1月15日
     * @since 2.0.0
     * @param sessionId
     * @param endTime
     * @param freeFlag
     * @throws BusinessException
     */
    Map<String, Object> updateSessionForClose(String sessionId, Long endTime,
                                              Integer freeFlag, Boolean isManual, Boolean isDeletePatient) throws BusinessException;


    /**
     * 更新会话推药标记
     * IConsultSessionService.updateSessionRecomFlag()
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     * @param consultSessionId
     */
    void updateSessionRecomFlag(Long consultSessionId);

}
