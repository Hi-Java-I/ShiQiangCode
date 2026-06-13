package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.ef.*;
import com.drstrong.health.cure.entity.ef.EfEvaluation;
import com.drstrong.health.cure.vo.ef.EfEvaluationVO;
import com.drstrong.health.cure.vo.ef.EvaluationConsultAvgVO;
import com.drstrong.health.cure.vo.ef.EvaluationScoreVO;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 评价 服务类
 * </p>
 *
 * @author lx
 * @since 2022-04-12
 */
public interface IEfEvaluationService extends IService<EfEvaluation> {


    /**
     * 根据主键查询
     *
     * @param evaluationId
     * @return {@link CommonResponse< EfEvaluationVO>}
     * @author lx
     * @date 2022/4/21 11:10
     */
    CommonResponse<EfEvaluationVO> detail(Long evaluationId);


    /**
     * 根据业务id和类型获取评价详情
     *
     * @param businessId
     * @param businessType
     * @return {@link CommonResponse< EfEvaluationVO>}
     * @author lx
     * @date 2022/4/12 17:08
     */
    CommonResponse<EfEvaluationVO> getOneByBusinessIdAndType(Long businessId, Integer businessType);

    /**
     * 保存问诊评价
     *
     * @param consultEvaluateDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2022/4/15 15:55
     */
    CommonResponse<Void> updateConsultEvaluate(ConsultEvaluationUpdateDTO consultEvaluateDTO);


    /**
     * 获取问诊id和评价信息对应的map
     *
     * @param consultIds
     * @return {@link Map< Long,  ConsultEvaluationDTO >}
     * @author lx
     * @date 2022/4/21 16:06
     */
    Map<Long, ConsultEvaluationDTO> getConsultEvaluationMapByConsultIds(List<Long> consultIds);

    /**
     * 生成问诊评价记录，并发送此消息
     *
     * @param consultId
     * @param groupId
     * @param patientId
     * @param doctorId
     * @return
     * @author lx
     * @date 2022/4/26 17:13
     */
    void saveConsultEvaluationAndSendMsg(Long consultId, String groupId, Long patientId, Long doctorId);

    /**
     * 计算医生平均满意度及得分
     * @param type
     * @param ucDoctorId
     * @return
     */
    EvaluationScoreVO score(Integer type, Long ucDoctorId);


    /**
     * 批量计算医生平均满意度及得分
     * @param doctorIds
     * @return
     */
    List<EvaluationScoreVO> batchScore(List<Long> doctorIds);


    /**
     * 分页评价列表
     * @param evaluationQueryDTO
     * @return
     */
    CommonResponse<EvaluationConsultAvgVO> getEvaluationPage(EvaluationQueryDTO evaluationQueryDTO, Integer role);

    /**
     * 医生平均评价分
     * @param evaluationQueryDTO
     * @return
     */
    CommonResponse<Map<Long, Double>> getDoctorAvgEvaluationScore(EvaluationQueryDTO evaluationQueryDTO);

    /**
     * 展示医助服务入口
     *
     * @param bdUcId
     * @param ucDoctorId
     * @param groupId
     * @return
     */
    Boolean showEvaluationEntrance(Long bdUcId, Long ucDoctorId, String groupId);

    /**
     * 保存医助服务评价
     */
    void saveAssistantServiceEvaluation(AssistantServiceEvaluationDTO evaluationDTO);

    /**
     * 发送im消息前判断是否加入Ai
     *
     * @param bdUcId
     * @param ucDoctorId
     * @return
     */
    Boolean sendMsgJoinAi(Long bdUcId, Long ucDoctorId);

    /**
     * 校验im群聊医助服务是否评价
     *
     * @param groupId
     * @return
     */
    Boolean checkAssistantServiceEvaluation(String groupId);


    /**
     *
     * @param groupId
     * @param startTime
     * @param endTime
     * @return
     */
    Integer getEvaluationCountByGroupIdAndTime(String groupId, Date startTime, Date endTime);

}
