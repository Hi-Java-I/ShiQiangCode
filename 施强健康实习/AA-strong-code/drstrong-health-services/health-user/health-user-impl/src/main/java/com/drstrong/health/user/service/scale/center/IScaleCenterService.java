package com.drstrong.health.user.service.scale.center;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.user.dto.request.scale.ScaleCenterClickEventTraceRequest;
import com.drstrong.health.user.dto.request.scale.ScaleCenterRecordFillRequest;
import com.drstrong.health.user.dto.response.ScaleCenterRecordFillResponse;
import com.drstrong.health.user.dto.response.activity.ActivityJoinResponse;
import com.drstrong.health.user.entity.scale.ScaleCenterEntity;
import com.drstrong.health.user.vo.scale.*;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/16 14:23
 * @ClassName: IScaleCenterService
 * @Description : 量表中心Service
 */
public interface IScaleCenterService extends IService<ScaleCenterEntity> {

    /**
     * 【患者端】量表测评——简单的测试量表
     *
     * @param roleId 角色ID
     * @param ucPatientId 患者用户中心ID
     * @return 量表简易VO类
     */
    ScaleSimpleVO simpleTestScale(Integer roleId, Long ucPatientId);

    /**
     * 【患者端】量表测评——大家都在测列表
     *
     * @return 分类关联量表VO类
     */
    ScaleCategoryVO everyoneTestScale();

    /**
     * 【患者端】量表测评——主题分类列表
     *
     * @param categoryCode 分类编码
     * @return 分类关联量表VO类（不带量表信息，只展示主题分类信息）
     */
    List<ScaleCategoryVO> topicDictList(String categoryCode);

    /**
     * 【患者端】量表测评——为你精选列表（根据医生所处科室推荐对应量表，如无推荐默认量表）
     *
     * @param doctorId 医生ID
     * @return 分类关联量表VO类
     */
    ScaleCategoryVO selectedListForYou(Long doctorId);


    /**
     * 【患者端】量表测评——测评记录
     *
     * @param patientId 患者ID
     * @param pageNum
     * @param pageSize
     * @return 填写量表记录
     */
    PageResult<ScaleCenterResultVO> queryScaleCenterResultList(Long patientId, Integer pageNum, Integer pageSize);

    /**
     * 【医生端】量表科室分类列表
     *
     * @param doctorId 医生ID，后续可能兼容用
     * @return 科室分类VO
     */
    List<ScaleDepartmentVO> queryDepartmentListForScaleCenter(Long doctorId);

    /**
     * 【医生端】量表项目标签列表
     *
     * @param doctorId 医生ID，后续可能兼容用
     * @return 医生加入项目列表
     */
    List<ActivityJoinResponse> queryProjectListForScaleCenter(Long doctorId);

    /**
     * 【定时任务】修改量表中心各个量表使用人数
     *
     * @param scaleCenterIdList 量表中心ID列表
     */
    void updateScaleUsageCountEveryDay(List<Long> scaleCenterIdList);

    /**
     * 【患者端】填写量表中心量表记录
     *
     * @param request 填写request
     * @return 填写response（用于展示结果页）
     */
    ScaleCenterRecordFillResponse fillScaleCenterRecord(ScaleCenterRecordFillRequest request);

    /**
     * 【患者端】获取填写量表中心量表详情
     *
     * @param scaleResultId 量表结果ID
     * @return 填写量表详情
     */
    ScaleCenterRecordFillVO fillScaleCenterRecordDetail(Long scaleCenterId, Long scaleResultId);

    /**
     * 量表测评模块点击埋点
     *
     * @param request
     */
    void saveScaleCenterClickEventTrace(ScaleCenterClickEventTraceRequest request);

    /**
     * 根据scaleResultId获取填写记录
     *
     * @param scaleResultId 量表结果ID
     * @return 量表结果详情
     */
    ScaleCenterResultVO queryScaleResultById(Long scaleResultId);

    /**
     * 查询所有量表中心列表
     *
     * @return
     */
    List<ScaleCenterEntity> queryAllScaleCenterList();


    /**
     * 根据用户中心ID和医生中心ID查询最近一次填写的量表结果
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    ScaleCenterFillVO queryLastScaleCenterResultByUcPatientIdAndUcDoctorId(Long ucDoctorId, Long ucPatientId);

}
