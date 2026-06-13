package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bs.doctor.domain.StandardDict;

/**
 * @author guoyongxiang
 * @date 2020/2/21 18:38
 * @since 1.0.0
 */
public interface IStandardDictDao {

    /**
     * 根据编码和类型查找
     * @param code
     * @param type
     * @return
     */
    StandardDict findByCodeAndType(String code, Integer type);
}
