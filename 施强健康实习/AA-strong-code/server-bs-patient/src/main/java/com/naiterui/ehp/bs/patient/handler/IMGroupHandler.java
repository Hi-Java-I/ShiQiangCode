package com.naiterui.ehp.bs.patient.handler;

import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.imapi.domain.dto.GroupMemberDTO;
import com.naiterui.ehp.bs.patient.mapper.InnerMapper;
import com.naiterui.ehp.bs.patient.vo.BdGroupMemberInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class IMGroupHandler {

    @Autowired
    private InnerMapper innerMapper;

    public List<GroupMemberDTO> addGrouMemberBD(List<GroupMemberDTO> members, Long doctorId) {
        log.info("addGrouMemberBD: doctorId:{}", doctorId);
        if (doctorId != null) {
            // 查询医生绑定的BD
            BdGroupMemberInfoVO doctorBindBdBaseInfo = innerMapper.getDoctorBindBdBaseInfo(doctorId);
            if (doctorBindBdBaseInfo != null) {
                GroupMemberDTO bd = new GroupMemberDTO();
                bd.setIdentityType(GroupMemberContant.ASSISTANT);
                bd.setUserId(doctorBindBdBaseInfo.getUcUserId());
                bd.setUsername(doctorBindBdBaseInfo.getUserName());
                members.add(bd);
            }
        }

        log.info("addGrouMemberBD: doctorId:{}, members:{}", doctorId, members);
        return members;
    }
}
