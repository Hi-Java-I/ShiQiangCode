/**
 * 
 */
package com.naiterui.ehp.bs.recommend.dao.impl;

import java.util.List;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bs.recommend.bean.RecommPresign;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.dao.IRecommPresignDao;

/**
 * 预签署信息数据操作
 * @author Ldl 
 * @since 1.0.0
 */
@Repository
public class RecommPresignDaoImpl extends DefaultBaseDaoImpl<RecommPresign,Long> implements IRecommPresignDao {

    @Override
    public List<RecommPresign> findRecommPresignListByRecommId(Long recommId) {
        DetachedCriteria criteria = this.createDetachedCriteria();
        criteria.add(Restrictions.eq("recommendId", recommId));
        return this.findByCriteria(criteria);
    }


}
