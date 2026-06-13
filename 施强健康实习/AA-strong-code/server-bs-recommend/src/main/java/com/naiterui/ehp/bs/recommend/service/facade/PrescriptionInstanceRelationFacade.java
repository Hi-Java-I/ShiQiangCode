package com.naiterui.ehp.bs.recommend.service.facade;

import com.drstrong.health.common.request.prescription.PrescriptionInstanceRequest;
import com.drstrong.health.common.response.prescription.ParentPreInstanceRelationResponse;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.order.model.old.prescription.request.QueryRecommendDetailRequest;
import com.naiterui.ehp.bp.bo.recommend.vo.RecommendIdAndSnVO;

import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2024/9/3 11:23
 */
public interface PrescriptionInstanceRelationFacade {

    /**
     * 根据父处方编号，查询处方实例
     *
     * @author liuqiuyi
     * @date 2024/9/3 11:25
     */
    List<PrescriptionInstanceRelationResponse> listByParentSn(Set<String> parentInstanceSnList);

    /**
     * 根据处方编号，查询处方实例信息
     *
     * @author liuqiuyi
     * @date 2024/9/19 15:27
     */
    List<PrescriptionInstanceRelationResponse> listByInstanceSnList(Set<String> instanceSnList);

    List<RecommendIdAndSnVO> queryRecommendIdAndSn(QueryRecommendDetailRequest queryRecommendDetailRequest);

    /**
     * 查询父处方实例
     *
     * @param request
     */
    List<ParentPreInstanceRelationResponse> queryParentPrescriptionInstance(PrescriptionInstanceRequest request);

    /**
     * 根据处方id获取处方父编号
     * @param instanceIdList
     * @return
     */
    List<String> queryParentSnByinstanceIdList(List<Long> instanceIdList);

    void closeFollowupByInstanceSnList(Set<String> instanceSnList);
}
