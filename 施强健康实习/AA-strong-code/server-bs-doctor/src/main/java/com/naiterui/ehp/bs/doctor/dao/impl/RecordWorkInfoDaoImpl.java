package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IRecordWorkInfoDao;
import com.naiterui.ehp.bs.doctor.domain.RecordWorkInfo;

/**
 * @author guoyongxiang
 * @date 2020/2/16 15:13
 * @since 1.0.0
 */
@Repository
public class RecordWorkInfoDaoImpl extends DefaultBaseDaoImpl<RecordWorkInfo, Long> implements IRecordWorkInfoDao {

    @Override
    public List<RecordWorkInfo> findByUserCodeOrderByEndDateDesc(String userCode) {
        return super.find("from RecordWorkInfo where userCode = ?", userCode);
    }

    @Override
    public void removeByUserCode(String userCode) {
        super.executeSQLResult("delete from record_work_info where user_code = ?", userCode);
    }
}
