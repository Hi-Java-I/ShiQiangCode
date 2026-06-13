package com.naiterui.ehp.bs.cms.modules.protocol.service.impl;

import com.drstrong.health.cooperation.hospital.model.response.ProtocolVo;
import com.naiterui.ehp.bs.cms.modules.protocol.remote.CooperationHospitalRemoteProService;
import com.naiterui.ehp.bs.cms.modules.protocol.service.ProtocolService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zxr
 */
@Service
@Slf4j
public class ProtocolServiceImpl implements ProtocolService {

    @Resource
    CooperationHospitalRemoteProService cooperationHospitalRemoteProService;

    @Override
    public List<ProtocolVo> getProtocol(Long userId) {
        if(userId == null){
            return null;
        }
        return cooperationHospitalRemoteProService.getProtocol(userId);
    }
}
