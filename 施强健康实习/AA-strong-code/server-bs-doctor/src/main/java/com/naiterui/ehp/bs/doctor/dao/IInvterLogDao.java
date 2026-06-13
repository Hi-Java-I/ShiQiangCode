package com.naiterui.ehp.bs.doctor.dao;

import java.util.Date;
import java.util.List;
import java.util.Set;

import com.naiterui.ehp.bp.domain.InvterLog;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;

/**
 * 医生推广信息
 *
 * @version 2015年6月28日 下午10:02:42 by chenlin
 * @Description 概述
 */
public interface IInvterLogDao extends IEntityDao<InvterLog, Long> {

    /**
     * 根据被邀请人id（医生id）查询邀请人id
     * IInvterLogDao.getInvterLogByInvteeId()
     * <p>@Param : invteeId 被邀请人id </p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2016年9月2日 上午10:52:59</p>
     *
     * @return :
     */
    InvterLog getInvterLogByInvteeId(Long invteeId);

    /**
     * 根据医生列表查询上级商务代表
     * InvterLogDaoImpl.getDoctorInviterBs()
     *
     * @param doctorIdSet
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2016年6月7日
     * @since 1.0.0
     */
    //List<DrBusinessVO> getDoctorInviterBs(Set<Long> doctorIdSet);


    Page<Long> getInviteeIdByInviterId(Long inviterId, Date changedAt, PageParamVO pageParamVO);

}
