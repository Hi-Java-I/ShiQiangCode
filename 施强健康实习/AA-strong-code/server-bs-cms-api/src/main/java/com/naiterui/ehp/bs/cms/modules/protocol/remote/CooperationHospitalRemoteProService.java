package com.naiterui.ehp.bs.cms.modules.protocol.remote;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.cooperation.hospital.model.response.ProtocolVo;
import com.drstrong.health.cooperation.hospital.remote.api.CooperationHospitalRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author zxr
 */
@Slf4j
@Service
public class CooperationHospitalRemoteProService {

    @Resource
    CooperationHospitalRemoteApi cooperationHospitalRemoteApi;

    public List<ProtocolVo> getProtocol(Long userId) {
        try {
            Result<List<ProtocolVo>> protocol = cooperationHospitalRemoteApi.getProtocol(userId);
            log.info("invoke into cooperation_hospital getProtocol() param{},result:{}",userId,protocol);
            if(Objects.isNull(protocol) || !protocol.isSuccess()){
                log.error("invoke into cooperation_hospital getProtocol() return is error!!");
                return null;
            }
            return protocol.getData();
        }catch (Exception e){
            log.error("invoke into cooperation_hospital getProtocol() an error occurred!! param:{}",userId,e);
        }
        return null;
    }


}
