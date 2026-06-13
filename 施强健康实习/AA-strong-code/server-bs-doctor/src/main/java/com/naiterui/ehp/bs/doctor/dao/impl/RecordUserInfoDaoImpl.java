package com.naiterui.ehp.bs.doctor.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IRecordUserInfoDao;
import com.naiterui.ehp.bs.doctor.domain.RecordUserInfo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

/**
 * @author guoyongxiang
 * @date 2020/2/16 15:13
 * @since 1.0.0
 */
@Repository
public class RecordUserInfoDaoImpl extends DefaultBaseDaoImpl<RecordUserInfo, Long> implements IRecordUserInfoDao {

    @Override
    public RecordUserInfo findByUserIdAndUserType(Long userId, Integer userType) {
        List<RecordUserInfo> list = super.find("from RecordUserInfo where userId = ? and userType = ?", userId, userType);
        if(list != null && list.size() > 0){
            return list.get(0);
        }
        return null;
    }

    @Override
    public List<RecordUserInfo> findListByUserIdAndUserType( Set<Long> userIdSet) {
        StringBuilder sql = new StringBuilder();
        sql.append("from RecordUserInfo where userId in (");
        userIdSet.forEach(u->sql.append(u + ","));
        String hsql = sql.substring(0, sql.length() - 1);
        hsql = hsql + ") and userType = 1";
        return super.find(hsql);
    }

    @Override
    public RecordUserInfo findByUserCode(String userCode) {
        List<RecordUserInfo> list = super.find("from RecordUserInfo where userCode = ?", userCode);
        if(list != null && list.size() > 0){
            return list.get(0);
        }
        return null;
    }
}
