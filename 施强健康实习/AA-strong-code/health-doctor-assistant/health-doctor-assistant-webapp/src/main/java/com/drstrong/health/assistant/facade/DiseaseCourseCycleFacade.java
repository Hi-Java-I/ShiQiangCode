package com.drstrong.health.assistant.facade;

import com.drstrong.health.assistant.cycle.msg.StartDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.cycle.msg.StopDiseaseCourseCycleMqMsg;
import com.drstrong.health.common.request.DiseaseCourseCycleQueryReq;
import com.drstrong.health.common.vo.fullcourseservices.DiseaseCourseCycleResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2024/11/12 15:40
 */
public interface DiseaseCourseCycleFacade {

    /**
     * 开启全病程周期
     *
     * @param startDiseaseCourseCycleMqMsg 开启全病程周期的消息体
     * @author liuqiuyi
     * @date 2024/11/13 10:50
     */
    void startDiseaseCourseCycle(StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg);

    /**
     * 停止全病程周期
     *
     * @author liuqiuyi
     * @date 2024/11/13 15:05
     */
    void stopDiseaseCourseCycle(StopDiseaseCourseCycleMqMsg stopDiseaseCourseCycleMqMsg);

    /**
     * 最近一次已闭环(结束)的全病程周期记录
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    DiseaseCourseCycleResponse lastClosedLoopDiseaseCourseCycle(Long ucDoctorId, Long ucPatientId);

    /**
     * 查询当前有效的全病程周期
     *
     * @author liuqiuyi
     * @date 2024/11/21 14:59
     */
    DiseaseCourseCycleResponse queryEffectiveCycle(Long ucDoctorId, Long ucPatientId);

    /**
     * 查询指定时间的全病程周期
     *
     * @author liuqiuyi
     * @date 2024/11/21 16:00
     */
    DiseaseCourseCycleResponse querySpecifyTimeCycle(Long ucDoctorId, Long ucPatientId, LocalDateTime specifyTime);

    /**
     * 根据全病程周期开始时间查询周期
     *
     * @param startTime
     * @param endTime
     * @return
     */
    List<DiseaseCourseCycleResponse> queryCycleByCycleStartTime(LocalDateTime startTime, LocalDateTime endTime);


    /**
     * 全病程ID查询全病程周期记录
     *
     * @param id
     * @return
     */
    DiseaseCourseCycleResponse queryDiseaseCourseCycleById(Long id);

    /**
     * 根据条件查询全病程周期列表
     *
     * @param req
     * @return
     */
    List<DiseaseCourseCycleResponse> queryDiseaseCourseCycleList(DiseaseCourseCycleQueryReq req);

    /**
     * 根据医生ID和患者ID查询全病程周期列表
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    List<DiseaseCourseCycleResponse> queryDiseaseCourseCycleListById(Long ucDoctorId, Long ucPatientId);
}
