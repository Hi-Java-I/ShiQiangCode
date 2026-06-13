package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IStandardDictDao;
import com.naiterui.ehp.bs.doctor.domain.StandardDict;

/**
 * @author guoyongxiang
 * @date 2020/2/21 18:39
 * @since 1.0.0
 */
@Repository
public class StandardDictDaoImpl extends DefaultBaseDaoImpl<StandardDict, Long> implements IStandardDictDao {

    @Override
    public StandardDict findByCodeAndType(String code, Integer type) {
        List<StandardDict> standardDictList = super.find("from StandardDict where code = ? and type = ?", code, type);
        if(standardDictList != null){
            return standardDictList.get(0);
        }
        return null;
    }
}
