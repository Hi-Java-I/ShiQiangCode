package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.cycle.msg.StartDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.cycle.msg.StopDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.entity.DiseaseCourseCycleEntity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 全病程周期
 *
 * @author liuqiuyi
 * @date 2024/11/12 15:15
 */
public interface DiseaseCourseCycleService extends IService<DiseaseCourseCycleEntity> {

    /**
     * 查询医患有效的全病程周期
     *
     * @author liuqiuyi
     * @date 2024/11/13 11:01
     */
    DiseaseCourseCycleEntity queryEffectiveCycle(Long ucPatientId, Long ucDoctorId);

    /**
     * [加锁] 开始全病程周期
     *
     * @author liuqiuyi
     * @date 2024/11/16 16:49
     */
    Long startCycleAsLock(StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg, String lockKey);

    /**
     * 开始全病程周期
     *
     * @param startDiseaseCourseCycleMqMsg 开启全病程周期参数
     * @author liuqiuyi
     * @date 2024/11/13 15:19
     */
    Long startCycle(StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg);

    /**
     * [加锁] 失效全病程周期
     *
     * @param stopDiseaseCourseCycleMqMsg 关闭全病程周期参数
     * @author liuqiuyi
     * @date 2024/11/13 15:19
     */
    void stopCycleAsLock(StopDiseaseCourseCycleMqMsg stopDiseaseCourseCycleMqMsg, String lockKey);

    /**
     * 失效全病程周期
     *
     * @param stopDiseaseCourseCycleMqMsg 关闭全病程周期参数
     * @author liuqiuyi
     * @date 2024/11/13 15:19
     */
    void stopCycle(StopDiseaseCourseCycleMqMsg stopDiseaseCourseCycleMqMsg);

    /**
     * 医患最后一次已闭环全病程记录
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    DiseaseCourseCycleEntity queryLastClosedLoopCycle(Long ucDoctorId, Long ucPatientId);

    /**
     * 查询指定时间的全病程周期
     *
     * @author liuqiuyi
     * @date 2024/11/21 16:09
     */
    DiseaseCourseCycleEntity querySpecifyTimeCycle(Long ucDoctorId, Long ucPatientId, LocalDateTime specifyTime);

    /**
     * 根据时间查询全病程周期记录
     *
     * @param startTime
     * @param endTime
     * @return
     */
    List<DiseaseCourseCycleEntity> queryCourseCycleByCycleTime(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据ID查询全病程周期记录
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    List<DiseaseCourseCycleEntity> queryCourseCycleById(Long ucDoctorId, Long ucPatientId);
}
