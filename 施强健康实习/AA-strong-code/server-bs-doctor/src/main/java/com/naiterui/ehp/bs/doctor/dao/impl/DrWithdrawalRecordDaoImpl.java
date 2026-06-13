/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrWithdrawalRecord;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrWithdrawalRecordDao;

/**
 * 提现审核记录
 * @author guoyongxiang
 * @since 2.0.0
 */
@Repository
public class DrWithdrawalRecordDaoImpl extends DefaultBaseDaoImpl<DrWithdrawalRecord, Long>
        implements IDrWithdrawalRecordDao {

    /**
     * 根据提现ID获取最后一条审核记录
     * DrWithdrawalRecordDaoImpl.getLastRecord()
     * @Author guoyongxiang
     * @Date 2016年1月15日
     * @since 2.0.0
     * @param withdrawalId
     * @return
     */
    @Override
    public DrWithdrawalRecord getLastRecord(Long withdrawalId) {
        String hql = "from DrWithdrawalRecord where withdrawalId=? order by createdAt desc";
        List<DrWithdrawalRecord> drWithdrawalRecord = this.findByLimit(hql, 1, withdrawalId);
        if (drWithdrawalRecord.size() > 0) {
            return drWithdrawalRecord.get(0);
        }
        return null;
    }
}
