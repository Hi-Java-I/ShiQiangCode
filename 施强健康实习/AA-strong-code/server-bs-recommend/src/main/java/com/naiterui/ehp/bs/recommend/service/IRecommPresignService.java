/**
 * 
 */
package com.naiterui.ehp.bs.recommend.service;

import java.util.List;

import com.naiterui.ehp.bs.recommend.bean.RecommPresign;

/**
 * 预签署信息
 * @author Ldl 
 * @since 1.0.0
 */
public interface IRecommPresignService {

    void saveRecommPresign(RecommPresign recommPresign);

    List<RecommPresign> getRecommPresignListByRecommId(Long recommId);

}
