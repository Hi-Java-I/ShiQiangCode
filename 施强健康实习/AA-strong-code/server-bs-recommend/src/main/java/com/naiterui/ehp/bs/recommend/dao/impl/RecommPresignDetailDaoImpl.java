/**
 * 
 */
package com.naiterui.ehp.bs.recommend.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bs.recommend.bean.RecommPrescription;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.dao.IRecommPresignDetailDao;

/**
 * @author Ldl 
 * @since 1.0.0
 */
@Repository
public class RecommPresignDetailDaoImpl extends DefaultBaseDaoImpl<RecommPrescription,Long> implements IRecommPresignDetailDao {

    @Override
    public List<RecommPrescription> findPresignDetailInOneRecomm(Long recommId) {
        String hql = " from RecommPrescription where recommendId=?";
        return this.find(hql, recommId);
    }


}
