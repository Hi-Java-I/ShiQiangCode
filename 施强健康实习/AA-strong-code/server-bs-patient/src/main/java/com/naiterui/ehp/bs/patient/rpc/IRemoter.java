package com.naiterui.ehp.bs.patient.rpc;

import java.util.List;
import java.util.Set;

import com.naiterui.ehp.bp.bo.cms.ConsultActivityBO;
import com.naiterui.ehp.bp.bo.cms.ConsultActivityDoctorBO;
import com.naiterui.ehp.bp.bo.consult.DoctorOrderTotalBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorBasicInfoBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorDetailInfoBO;
import com.naiterui.ehp.bp.bo.emr.consult.ConsultRoomOrderBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.serve.AreaBO;
import com.naiterui.ehp.bp.bo.serve.InquiryDoctorBO;
import com.naiterui.ehp.bp.bo.serve.MedicalChargeBO;
import com.naiterui.ehp.bp.utils.qr.WeixinResponseData;

/**
 * 远程服务调用
 * @author lichaopi
 * @since 2.16.0
 */
public interface IRemoter {
    /**
     * 根据咨询活动id调用cms中的咨询活动
     * IRemoter.getConsultActivityById()
     * @Author lichaopi
     * @Date 2018年3月16日
     * @since 1.0.0
     * @return
     * @throws BusinessException
     */
    ConsultActivityBO getConsultActivityById(Long consultActivityId) throws BusinessException;

    /**
     * 根据活动id分页查询
     * IRemoter.getConsultActivityDoctorByPage()
     * @Author lichaopi
     * @Date 2018年3月16日
     * @since 1.0.0
     * @return
     * @throws BusinessException
     */
    PageVO<ConsultActivityDoctorBO> getConsultActivityDoctorByPage(Long consultActivityId, int page, int num) throws BusinessException;

    /**
     * 根据咨询活动id和医生id查询当前医生咨询活动费用和是否在活动中
     * IRemoter.getConsultActivityDoctorCost()
     * @Author lichaopi
     * @Date 2018年3月16日
     * @since 1.0.0
     * @param consultActivityId
     * @param doctorId
     * @return
     * @throws BusinessException
     */
    ConsultActivityDoctorBO getConsultActivityDoctorCost(Long consultActivityId, Long doctorId) throws BusinessException;

    /**
     * 线上诊室，用户差评，修改订单状态
     * @Author lijiafu
     * @Date 2018年9月13日
     * @since 1.0.0
     * @param sessionId
     * @return
     * @throws BusinessException
     */
    String getNegativeComment(String sessionId) throws BusinessException;

    /**
     * 线上诊室，通过sessionId获取订单信息
     * @Author lijiafu
     * @Date 2018年9月13日
     * @since 1.0.0
     * @param sessionId
     * @return
     * @throws BusinessException
     */
    ConsultRoomOrderBO getConsultRoomOrderBySessionId(String sessionId) throws BusinessException;

    /**
     * 获取医生资费价格
     * IRemoter.getDoctorCharge()

     * @Date 2018年9月12日
     * @since 2.24
     * @param doctorId
     * @return
     * @throws BusinessException
     */
    MedicalChargeBO getDoctorCharge(Long doctorId, Long patientId) throws BusinessException;

    /**
     * 获取医生城市列表
     * IRemoter.getDoctorCityList()

     * @Date 2018年9月13日
     * @since 2.24
     * @param departmentId
     * @return
     * @throws BusinessException
     */
    List<AreaBO> getDoctorCityList(Integer departmentId) throws BusinessException;

    /**
     * 获取找医生可选医生列表
     * IRemoter.getOptionalDoctorList()

     * @Date 2018年9月13日
     * @since 2.24
     * @param departmentId
     * @param cityId
     * @param titleId
     * @param pageParamVO
     * @return
     * @throws BusinessException
     */
    PageVO<InquiryDoctorBO> getOptionalDoctorList(Integer departmentId, Integer cityId, Integer titleId, PageParamVO pageParamVO)
            throws BusinessException;

    /**
     * 获取医生咨询购买数
     * IRemoter.getDoctorOrderTotalList()

     * @Date 2018年9月17日
     * @since 2.24
     * @param doctorIdSet
     * @return
     * @throws BusinessException
     */
    List<DoctorOrderTotalBO> getDoctorOrderTotalList(Set<Long> doctorIdSet) throws BusinessException;

    /**
     * 根据sessionId查询本次咨询积分信息
     * @Description
     * @author dongqing
     * @version
     * @date 2018年9月17日
     * @param sessionId
     * @return
     * @throws BusinessException
     *         ConsultRoomOrderBO
     */
    ConsultRoomOrderBO queryConsultRoomOrderBO(String sessionId) throws BusinessException;

    /**
     * 设置医生对患者的默认图文咨询费
     * @param patientId
     * @param doctorId
     * @throws BusinessException
     */
    void addDoctorDefaultMessageCharge(Long patientId, Long doctorId) throws BusinessException;

    /**
     * 根据医生id获取医生详情
     *
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     */
    DoctorDetailInfoBO getDoctorDetailInfo(Long doctorId) throws BusinessException;

    /**
     * 生成医生自定义二维码
     *
     * @param doctorId
     * @param qrcodeId
     *
     * @return
     *
     * @throws BusinessException
     */
    WeixinResponseData createDoctorCustomQrcode(Long doctorId, Long qrcodeId) throws BusinessException;

    /**
     * 批量获取医生基础信息
     *
     * @param idSet
     *
     * @return
     *
     * @throws BusinessException
     */
    List<DoctorBasicInfoBO> getDoctorBasicInfo(Set<Long> idSet);

    /**
     * 获取处方详情
     *
     * @param recomId
     *
     * @return
     */
    MedicationRecomBO getRecomDetail(Long recomId);
}
