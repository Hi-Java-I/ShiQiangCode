package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrWithdrawalRecord;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IDrWithdrawalRecordDao extends IEntityDao<DrWithdrawalRecord, Long> {

    /**
     * 根据提现ID获取最后一条审核记录
     * DrWithdrawalRecordDaoImpl.getLastRecord()
     * @Author guoyongxiang
     * @Date 2016年1月15日
     * @since 2.0.0
     * @param withdrawalId
     * @return
     */
    DrWithdrawalRecord getLastRecord(Long withdrawalId);
}