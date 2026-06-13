package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.QuickReply;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IQuickReplyDao extends IEntityDao<QuickReply, Integer> {

    /**
     * 
     * <根据医生ID获取快捷回复列表>
     * 
     * @param doctorId
     * @return List<PatientGroup> <快捷回复列表>
     * @Throws 异常信息
     * @History 2015-6-18 下午1:36:37 by guoyongxiang
     */
    List<QuickReply> findQuickReplyList(Long doctorId);
    
    /**
     * 
     * <向医生添加默认的快捷回复模板>
     * 
     * @param doctorId
     * @return List<PatientGroup> <快捷回复列表>
     * @Throws 异常信息
     * @History 2015-6-18 下午1:36:37 by guoyongxiang
     */
    void saveBatch(List<String> replys, Long doctorId);

}