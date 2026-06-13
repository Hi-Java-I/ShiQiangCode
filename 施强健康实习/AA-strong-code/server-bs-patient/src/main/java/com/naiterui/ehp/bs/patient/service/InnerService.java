package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bp.bo.im.group.GroupMembers;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/8/25
 * @Description:
 */
public interface InnerService {
    /**
     * 根据医生id获取已经授权的医药代表信息
     * @param doctorId
     */
    GroupMembers getAuthorizeAssistantInfo(Long doctorId);
    
    /**
     * 根据医生id获取已经授权的医药代表信息
     * @param doctorId
     */
    List<GroupMembers> getAuthorizeAssistantInfos(List<Long> doctorIds);

    /**
     * 根据医生id获取医药代表信息
     * @param doctorId
     * @return
     */
    GroupMembers getAuthorizeAssistantInfoWithoutStatus(Long doctorId);

}
