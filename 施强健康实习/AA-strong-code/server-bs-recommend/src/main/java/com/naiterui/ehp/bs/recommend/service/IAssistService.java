package com.naiterui.ehp.bs.recommend.service;


import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.vo.prescription.UnifiedPrescriptionInstanceInfoVO;
import com.drstrong.health.order.model.vo.RecomMaxEndTimeVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bs.recommend.controller.request.SimpleIdRequest;
import com.naiterui.ehp.bs.recommend.controller.response.SimpleDrugRemindResponse;
import com.naiterui.ehp.bs.recommend.vo.health.OfflineRecomMaxEndTimeVO;
import org.springframework.data.domain.Pageable;

import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.vo.assist.DrRevisitVO;
import com.naiterui.ehp.bs.recommend.vo.assist.DrugRemindParamVO;
import com.naiterui.ehp.bs.recommend.vo.assist.DrugRemindVO;
import com.naiterui.ehp.bs.recommend.vo.assist.OrderParamVO;
import com.naiterui.ehp.bs.recommend.vo.assist.PtRevisitVO;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Date;
import java.util.List;

/**
 * @author gaoliangliang
 * @date 2019-06-20 14:26
 * @since 1.0.0
 */
public interface IAssistService {
    void orderComplete(OrderParamVO orderParamVO);


    PtRevisitVO ptRevisit(Long udDoctorId, Long ucPatientId, Date nowZero) throws BusinessException;


    DrugRemindVO drugRemind(Long recomId);

    List<DrugRemindVO> drugRemindList(Long patientId);


    void saveDrugRemind(DrugRemindParamVO drugRemindParamVO) throws BusinessException;

    PageVO<DrRevisitVO> drRevisit(Long doctorId, Pageable pageable);

    void remindCallBack(Long recomId);

    void revisitCallBack();


    PageVO<List<DrugRemindVO>> drugRemindHistoryList(Long patientId, PageParamVO pageParamVO);

    /**
     * 获取用药提醒历史记录
     * 因为存在分页，所以不能在controller层做聚合
     * @param ucPatientId
     * @param pageParamVO
     * @return
     */
    PageVO<List<DrugRemindVO>> drugRemindHistoryListByUcPatientId(Long ucPatientId, PageParamVO pageParamVO);

    void del(String id);

    DrugRemindVO detail(String id);

    void remindValidCallback(Long orderItemId);

    /**
     * 根据医患ID集合批量获取用药到期时间
     * @param idRequestList
     * @return
     */
    List<SimpleDrugRemindResponse> selectLongestDrugDueByDoctorPatientId(List<SimpleIdRequest> idRequestList);

    /**
     * 西药处方查询医生的用药到期患者
     */
    List<RecomMaxEndTimeVO> getDrugByDoctorIdAndDate(Long doctorId);

    /**
     * 批量获取线上线下处方的最大用药时间
     * 销售的获取患者最大的用药时间，包括线上处方和线下处方。如果两则都有，取较大的那个。
     *
     * @param idRequestList
     * @return {@link List}<{@link OfflineRecomMaxEndTimeVO}>
     */
    List<OfflineRecomMaxEndTimeVO> batchGetOnlineAndOfflineMaxUseDrugTime(List<SimpleIdRequest> idRequestList);


    /**
     * 患者最新处方
     * @param request
     * @return
     */
    List<UnifiedPrescriptionInstanceInfoVO> patientLastPrescription(QueryPrescriptionRequest request);
}
