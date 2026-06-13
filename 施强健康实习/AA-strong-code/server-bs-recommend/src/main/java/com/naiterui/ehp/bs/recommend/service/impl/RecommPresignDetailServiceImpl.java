/**
 *
 */
package com.naiterui.ehp.bs.recommend.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.RecommPrescription;
import com.naiterui.ehp.bs.recommend.dao.IRecommPresignDetailDao;
import com.naiterui.ehp.bs.recommend.service.IRecommPresignDetailService;

/**
 * 预签署文件明细
 * @author Ldl
 * @since 1.0.0
 */
@Service
public class RecommPresignDetailServiceImpl implements IRecommPresignDetailService {

    @Autowired
    private IRecommPresignDetailDao recommPrescriptionDetailDao;

    /**
     * @Author Ldl
     * @Date 2017年8月7日
     * @since 1.0.0
     * @throws BusinessException
     * @see IRecommPresignDetailService#saveBatchRecommPresignDetail()
     */
    @Override
    public void saveBatchRecommPresignDetail(List<RecommPrescription> recommPresignDetails) {
        for (RecommPrescription recommPresignDetail : recommPresignDetails) {
            this.recommPrescriptionDetailDao.save(recommPresignDetail);
        }

    }

    /**
     * @Author Ldl
     * @Date 2017年8月7日
     * @since 1.0.0
     * @return
     * @throws BusinessException
     * @see IRecommPresignDetailService#findPresignDetailInOneRecomm()
     */
    @Override
    public List<RecommPrescription> findPresignDetailInOneRecomm(Long recommId) {
        return this.recommPrescriptionDetailDao.findPresignDetailInOneRecomm(recommId);
    }

}
