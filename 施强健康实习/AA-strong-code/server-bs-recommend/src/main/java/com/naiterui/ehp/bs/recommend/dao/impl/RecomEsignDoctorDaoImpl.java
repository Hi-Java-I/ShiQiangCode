package com.naiterui.ehp.bs.recommend.dao.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.naiterui.ehp.bs.recommend.bean.ChineseDiagnosis;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.bean.RecomEsignDoctor;
import com.naiterui.ehp.bs.recommend.dao.IRecomEsignDoctorDao;

/**
 * @author guoyongxiang
 * @date 2019-07-31 13:19
 * @since 1.0.0
 */
@Repository
public class RecomEsignDoctorDaoImpl extends DefaultBaseDaoImpl<RecomEsignDoctor, Long> implements IRecomEsignDoctorDao {


    @Override
    public RecomEsignDoctor findByDoctorId(Long doctorId) {

        List<RecomEsignDoctor> recomEsignDoctors = super.find("from RecomEsignDoctor where doctorId=?", doctorId);
        if (!recomEsignDoctors.isEmpty()) {
            return recomEsignDoctors.get(0);
        }
        return null;
    }

    @Override
    public List<RecomEsignDoctor> findByStartAndEndDate(Date startDate, Date endDate) {
        return super.find("from RecomEsignDoctor where createdAt between ? and ?", startDate, endDate);
    }

    @Override
    public List<RecomEsignDoctor> findDoctorUpdateVersionList() {
        return super.find("from RecomEsignDoctor where update_version=0");
    }

    @Override
    public List<RecomEsignDoctor> findDoctorUpdateVersionDoctorIdsList(List<Long> doctorIds) {
        List<RecomEsignDoctor> list = new ArrayList<>();
        if (doctorIds == null || doctorIds.isEmpty()) {
            return list;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < doctorIds.size(); i++) {
            sb.append("?").append(",");
        }
        if (sb.lastIndexOf(",") == sb.length() - 1) {
            sb.deleteCharAt(sb.lastIndexOf(","));
        }
        if (sb.length() > 0) {
            String hql = "from RecomEsignDoctor where update_version=0 and doctor_id in (" + sb.toString() + ")";
            list = super.find(hql, doctorIds.toArray());
        }
        return list;
    }

}
