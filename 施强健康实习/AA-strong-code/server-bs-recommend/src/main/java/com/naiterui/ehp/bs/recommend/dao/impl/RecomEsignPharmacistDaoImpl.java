package com.naiterui.ehp.bs.recommend.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.bean.RecomEsignDoctor;
import com.naiterui.ehp.bs.recommend.bean.RecomEsignPharmacist;
import com.naiterui.ehp.bs.recommend.dao.IRecomEsignPharmacistDao;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * @author guoyongxiang
 * @date 2019-07-23 17:38
 * @since 1.0.0
 */
@Repository
public class RecomEsignPharmacistDaoImpl extends DefaultBaseDaoImpl<RecomEsignPharmacist, Long> implements IRecomEsignPharmacistDao {


    @Override
    public RecomEsignPharmacist findByPharmacistId(Long pharmacistId) {
        List<RecomEsignPharmacist> list = super.find("from RecomEsignPharmacist where pharmacistId = ?", pharmacistId);
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }


    @Override
    public RecomEsignPharmacist findByPharmacistIdAndStatus(Long pharmacistId, Integer status) {
        List<RecomEsignPharmacist> list = super.find("from RecomEsignPharmacist where pharmacistId = ? and status = ?", pharmacistId, status);
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }


    @Override
    public List<RecomEsignPharmacist> findAllPharmacistOrderByIdDescLimit(Integer status, Integer type, Integer agencyId,Integer recomType,Integer limit) {
        return super.findByLimit("from RecomEsignPharmacist where status=? and type=? and agency_id=? and pharmacist_type = ? order by id desc", limit, status, type,agencyId,recomType);
    }

    @Override
    public List<RecomEsignPharmacist> findAllPharmacist() {
        return this.find("from RecomEsignPharmacist where status = 1");
    }

    @Override
    public List<RecomEsignPharmacist> findAllUpdateVersionPharmacist() {
        return this.find("from RecomEsignPharmacist where update_version=0");
    }

    @Override
    public List<RecomEsignPharmacist> findAllListUpdateVersionPharmacist(List<Long> pharmacistIdList) {
        List<RecomEsignPharmacist> list = new ArrayList<>();
        if (pharmacistIdList == null || pharmacistIdList.isEmpty()) {
            return list;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pharmacistIdList.size(); i++) {
            sb.append("?").append(",");
        }
        if (sb.lastIndexOf(",") == sb.length() - 1) {
            sb.deleteCharAt(sb.lastIndexOf(","));
        }
        if (sb.length() > 0) {
            String hql = "from RecomEsignPharmacist where update_version=0 and pharmacist_id in (" + sb.toString() + ")";
            list = super.find(hql, pharmacistIdList.toArray());
        }
        return list;
    }
}
