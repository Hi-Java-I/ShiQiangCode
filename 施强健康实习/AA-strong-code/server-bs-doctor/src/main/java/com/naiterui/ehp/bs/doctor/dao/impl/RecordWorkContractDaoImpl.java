package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IRecordWorkContractDao;
import com.naiterui.ehp.bs.doctor.domain.RecordWorkContract;

/**
 * @author guoyongxiang
 * @date 2020/2/16 15:13
 * @since 1.0.0
 */
@Repository
public class RecordWorkContractDaoImpl extends DefaultBaseDaoImpl<RecordWorkContract, Long> implements IRecordWorkContractDao {

    @Override
    public List<RecordWorkContract> findAllByUserCode(String userCode) {
        return super.find("from RecordWorkContract where userCode = ?", userCode);
    }

    @Override
    public void removeByUserCode(String userCode) {
        super.executeSQLResult("delete from record_work_contract where user_code = ?", userCode);
    }
}
