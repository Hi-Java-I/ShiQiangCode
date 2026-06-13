/**
 * 
 */
package com.naiterui.ehp.bs.recommend.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bs.recommend.bean.RecommPresign;
import com.naiterui.ehp.bs.recommend.dao.IRecommPresignDao;
import com.naiterui.ehp.bs.recommend.service.IRecommPresignService;

/**
 * @author Ldl 
 * @since 1.0.0
 */
@Service
public class RecommPresignServiceImpl implements IRecommPresignService {

    @Autowired
    private IRecommPresignDao recommPresignDao;

    @Override
    public void saveRecommPresign(RecommPresign recommPresign) {
        this.recommPresignDao.save(recommPresign);
    }

    @Override
    public List<RecommPresign> getRecommPresignListByRecommId(Long recommId) {
        return this.recommPresignDao.findRecommPresignListByRecommId(recommId);
    }

}
