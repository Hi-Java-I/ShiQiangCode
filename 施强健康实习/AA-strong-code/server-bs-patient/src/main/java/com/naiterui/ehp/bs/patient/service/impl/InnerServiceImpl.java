package com.naiterui.ehp.bs.patient.service.impl;

import com.naiterui.ehp.bp.bo.im.group.GroupMembers;
import com.naiterui.ehp.bs.patient.mapper.InnerMapper;
import com.naiterui.ehp.bs.patient.service.InnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * @Auther: lw
 * @Date: 2020/8/25
 * @Description:
 */
@Service
public class InnerServiceImpl implements InnerService {
    
    @Autowired
    private InnerMapper innerMapper;
    
    @Override
    @Transactional(readOnly = true)
    public GroupMembers getAuthorizeAssistantInfo(Long doctorId) {
        return innerMapper.selectAuthorizeAssistantInfo(doctorId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<GroupMembers> getAuthorizeAssistantInfos(List<Long> doctorIds) {
        //注：为了方便，此接口中GroupMembers的createTime 代表doctorId
        return innerMapper.selectAuthorizeAssistantInfos(doctorIds);
    }

    @Override
    @Transactional(readOnly = true)
    public GroupMembers getAuthorizeAssistantInfoWithoutStatus(Long doctorId) {
        return innerMapper.selectAuthorizeAssistantInfoWithoutStatus(doctorId);
    }

}