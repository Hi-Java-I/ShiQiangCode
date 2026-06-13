package com.naiterui.ehp.bs.doctor.dao.impl;

import com.naiterui.ehp.bp.domain.InvterLog;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bs.doctor.dao.IInvterLogDao;

import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Repository
public class InvterLogDaoImpl extends CompatibleBaseDaoImpl<InvterLog, Long> implements IInvterLogDao {

    /**
     * 根据被邀请人id（医生id）查询邀请人id--该方法已经存在，但是之前制定了数据源（读写库），固重写该方法
     * InvterLogDaoImpl.getInvterLogByInvteeId()
     * <p>@Param : invteeId 被邀请人id </p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2016年9月2日 上午10:54:29</p>
     *
     * @return :
     */
    @Override
    public InvterLog getInvterLogByInvteeId(Long invteeId) {
        List<InvterLog> invterLog = super.find("from InvterLog where inviteeId=?", invteeId);
        if (invterLog != null && invterLog.size() > 0) {
            return invterLog.get(0);
        }
        return null;
    }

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
     *//*
    @Override
    public List<DrBusinessVO> getDoctorInviterBs(Set<Long> doctorIdSet) {
        if (doctorIdSet != null && doctorIdSet.size() > 0) {
            StringBuilder bd = new StringBuilder();
            String doctorIdStr = doctorIdSet.toString().substring(1, doctorIdSet.toString().length() - 1);
            bd.append("select inv.invitee_id doctorId,bs.id businessId,bs.real_name businessName,bs.phone_num businessPhone from dr_business_deputy bs");
            bd.append(" join dr_invter_log inv on bs.id=inv.inviter_id and inv.inviter_type=? and inv.invitee_id in (");
            bd.append(doctorIdStr).append(")");
            return this.sqlQuery2Bean(DrBusinessVO.class, bd.toString(), InvterLog.INVITER_TYPE_BS);
        } else {
            return null;
        }

    }*/
    @Override
    public Page<Long> getInviteeIdByInviterId(Long inviterId, Date changedAt, PageParamVO pageParamVO) {
        String hql = "select inviteeId from InvterLog where inviterId=? and createdAt >= ? order by createdAt desc";
        return this.pagedQueryForAny(hql, pageParamVO.getPage(), pageParamVO.getNum(), inviterId, changedAt);

    }

}
