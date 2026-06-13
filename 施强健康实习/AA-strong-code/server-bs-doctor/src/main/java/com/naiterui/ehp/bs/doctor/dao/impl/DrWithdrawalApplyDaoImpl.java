/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrWithdrawalApply;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.dao.IDrWithdrawalApplyDao;

/**
 * 医生申请提现持久层
 * @author guoyongxiang
 * @since 2.0.0
 */
@Repository
public class DrWithdrawalApplyDaoImpl extends DefaultBaseDaoImpl<DrWithdrawalApply, Long> implements IDrWithdrawalApplyDao {

    /**
     * @Author guoyongxiang
     * @Date 2016年1月14日
     * @since 2.0.0
     * @param doctorId
     * @return
     * @see IDrWithdrawalApplyDao#getLastCard(java.lang.Long)
     */
    @Override
    public DrWithdrawalApply getLastCard(Long doctorId) {
        String hql = "from DrWithdrawalApply where doctorId=? order by createdAt desc";

        List<DrWithdrawalApply> applys = this.findByLimit(hql, 1, doctorId);
        if (applys != null && applys.size() > 0) {
            return applys.get(0);
        }
        return null;
    }

    /**
     * DrWithdrawalApplyDaoImpl.getApplyListByPage()
     * @Author guoyongxiang
     * @Date 2016年1月14日
     * @since 2.0.0
     * @param doctorId
     * @param page
     * @param num
     * @return
     */
    @Override
    public Page<DrWithdrawalApply> getApplyListByPage(Long doctorId, int page, int num) {
        String hql = "from DrWithdrawalApply where doctorId=? order by createdAt";
        return this.pagedQuery(hql, page, num, doctorId);
    }

    /**
     * DrWithdrawalApplyDaoImpl.getApplyById()
     * @Author guoyongxiang
     * @Date 2016年1月15日
     * @since 2.0.0
     * @param doctorId
     * @param id
     * @return
     */
    @Override
    public DrWithdrawalApply getApplyById(Long doctorId, Long id) {
        String hql = "from DrWithdrawalApply where doctorId=? and id=?";
        List<DrWithdrawalApply> applys = this.find(hql, doctorId, id);
        if (applys.size() > 0) {
            return applys.get(0);
        }
        return null;
    }
}
