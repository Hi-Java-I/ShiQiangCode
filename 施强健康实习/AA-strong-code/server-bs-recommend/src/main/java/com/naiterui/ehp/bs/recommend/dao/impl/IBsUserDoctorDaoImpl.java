package com.naiterui.ehp.bs.recommend.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.bean.BsUserDoctor;
import com.naiterui.ehp.bs.recommend.dao.IBsUserDoctorDao;
import org.hibernate.query.Query;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/7/29
 * @Description:
 */
@Repository
public class IBsUserDoctorDaoImpl extends DefaultBaseDaoImpl<BsUserDoctor, Long> implements IBsUserDoctorDao {
    @Override
    public Long getBussinessIdByDoctorId(Long doctorId) {
        String sql = "SELECT business_id FROM bs_user_doctor WHERE doctor_id = ? AND ud_status = 0 limit 1";
        Query<?> sqlQuery = super.getSQLQuery(sql, doctorId);
        List<?> resultList = sqlQuery.getResultList();
        if(CollectionUtils.isEmpty(resultList)){
            return null;
        }
        return Long.valueOf(resultList.get(0).toString());
    }
}