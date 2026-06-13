/**
 *
 */
package com.naiterui.ehp.bs.recommend.service;

import java.util.List;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.RecommPrescription;

/**
 * @author Ldl
 * @since 1.0.0
 */
public interface IRecommPresignDetailService {

    void saveBatchRecommPresignDetail(List<RecommPrescription> recommPresignDetails);

    List<RecommPrescription> findPresignDetailInOneRecomm(Long recommId) throws BusinessException;

}
