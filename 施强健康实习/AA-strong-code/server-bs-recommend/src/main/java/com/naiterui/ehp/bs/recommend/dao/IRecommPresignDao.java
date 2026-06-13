/**
 * 
 */
package com.naiterui.ehp.bs.recommend.dao;

import java.util.List;

import com.naiterui.ehp.bs.recommend.bean.RecommPresign;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 预签署信息表数据操作
 * @author Ldl 
 * @since 1.0.0
 */
public interface IRecommPresignDao extends IEntityDao<RecommPresign,Long> {

    List<RecommPresign> findRecommPresignListByRecommId(Long recommId);

}
