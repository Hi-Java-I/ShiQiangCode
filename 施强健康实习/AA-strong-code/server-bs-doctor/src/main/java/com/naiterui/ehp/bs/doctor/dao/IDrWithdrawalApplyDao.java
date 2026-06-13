package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrWithdrawalApply;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;

public interface IDrWithdrawalApplyDao extends IEntityDao<DrWithdrawalApply, Long> {

    /**
     * 获取上次提现银行卡
     * DrWithdrawalApplyDaoImpl.getLastCard()
     * @Author guoyongxiang
     * @Date 2016年1月14日
     * @since 2.0.0
     * @return
     */
    DrWithdrawalApply getLastCard(Long doctorId);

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
    Page<DrWithdrawalApply> getApplyListByPage(Long doctorId, int page, int num);

    /**
     * DrWithdrawalApplyDaoImpl.getApplyById()
     * @Author guoyongxiang
     * @Date 2016年1月15日
     * @since 2.0.0
     * @param doctorId
     * @param id
     * @return
     */
    DrWithdrawalApply getApplyById(Long doctorId, Long id);

}