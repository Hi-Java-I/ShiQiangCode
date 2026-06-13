package com.naiterui.ehp.bs.cms.modules.protocol.service;


import com.drstrong.health.cooperation.hospital.model.response.ProtocolVo;

import java.util.List;

/**
 *
 * @author zxr
 */
public interface ProtocolService {

    /**
     * 根据用户Id查询用户对于协议信息
     * @param userId
     * @return
     */
    List<ProtocolVo> getProtocol(Long userId);



}
