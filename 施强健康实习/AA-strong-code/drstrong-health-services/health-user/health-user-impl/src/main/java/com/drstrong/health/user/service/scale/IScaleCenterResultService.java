package com.drstrong.health.user.service.scale;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.scale.ScaleCenterResultEntity;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/16 14:33
 * @ClassName: IScaleCenterResultService
 * @Description : 量表中心结果记录Service
 */
public interface IScaleCenterResultService extends IService<ScaleCenterResultEntity> {

    /**
     * 通过量表中心量表ID和填写人用户ID查询量表结果
     *
     * @param scaleCenterId 量表中心量表ID
     * @param writingUserType 填写人角色ID
     * @param writingUserId 填写人用户ID
     * @return 量表结果
     */
    List<ScaleCenterResultEntity> queryScaleResultByScaleCenterIdAndWritingUserTypeAndUserId(Long scaleCenterId, Integer writingUserType, Long writingUserId);

    /**
     * 通过量表结果ID查询量表结果填写记录
     *
     * @param scaleResultId 量表结果ID
     * @param scaleResultStatus 量表填写状态，0未填写，1已填写
     * @return 量表结果填写记录
     */
    ScaleCenterResultEntity queryScaleResultByScaleResultIdAndStatus(Long scaleResultId, Integer scaleResultStatus);

    /**
     * 根据就诊人批量查询量表结果填写记录
     *
     * @param patientProfileIdList 就诊人ID列表
     * @param scaleStatus 0-未填写，1-已填写
     * @return 量表结果
     */
    List<ScaleCenterResultEntity> queryScaleResultByWritingProfileIdListAndScaleStatus(List<Long> patientProfileIdList, Integer scaleStatus);

    /**
     * 根据填写人名称和首字母拼音模糊查询结果记录
     *
     * @param keyStr
     * @return
     */
    List<ScaleCenterResultEntity> queryScaleResultByWritingNameAndFirstPinyin(String keyStr);

    /**
     * 根据结果ID列表查询量表结果填写记录
     *
     * @param resultIdList
     * @return
     */
    List<ScaleCenterResultEntity> queryScaleResultByScaleResultIdList(List<Long> resultIdList);

    /**
     * 根据UC患者ID和UC医生ID查询最近一次的量表结果填写记录
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    ScaleCenterResultEntity queryLastScaleCenterResultByUcPatientIdAndUcDoctorId(Long ucDoctorId, Long ucPatientId);
}
