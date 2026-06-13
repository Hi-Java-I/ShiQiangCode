/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrWithdrawalDetail;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrWithdrawalDetailDao;

/**
 * 提现详情
 * @author guoyongxiang
 * @since 2.0.0
 */
@Repository
public class DrWithdrawalDetailDaoImpl extends DefaultBaseDaoImpl<DrWithdrawalDetail, Long>
        implements IDrWithdrawalDetailDao {

}
