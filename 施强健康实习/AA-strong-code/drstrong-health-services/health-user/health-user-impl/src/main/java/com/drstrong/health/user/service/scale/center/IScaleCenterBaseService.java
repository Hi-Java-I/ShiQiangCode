package com.drstrong.health.user.service.scale.center;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.scaleCenter.*;
import com.drstrong.health.user.dto.UpdateScaleResultProfileDTO;
import com.drstrong.health.user.dto.request.scale.ScaleCenterBaseParam;
import com.drstrong.health.user.dto.request.scale.ScaleCenterResultPageRequest;
import com.drstrong.health.user.entity.scale.ScaleCenterEntity;
import com.drstrong.health.user.vo.scale.*;

import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/9/24 9:39
 * @ClassName: IScaleCenterBaseService
 * @Description : 量表中心基础查询服务
 */
public interface IScaleCenterBaseService {

    /**
     * 根据量表中心量表ID查询量表记录
     *
     * @param scaleCenterId 量表中心ID
     * @return 量表中心信息
     */
    ScaleCenterEntity queryScaleSimpleInfoById(Long scaleCenterId);

    /**
     * 根据量表中心量表ID查询量表记录
     *
     * @param scaleCenterIds 量表中心ID列表
     * @param scaleCenterStatus 量表中心量表状态
     * @return 量表中心信息
     */
    List<ScaleCenterEntity> queryScaleSimpleInfoByIds(List<Long> scaleCenterIds, Integer scaleCenterStatus);

    /**
     * 查询所有的量表记录
     *
     * @param scaleType 量表类型
     * @return 量表中心信息
     */
    List<ScaleCenterEntity> queryAllScaleSimpleList(Integer scaleType);

    /**
     * 按照量表名称、首字母、全拼音模糊查询量表记录
     *
     * @param roleId 角色ID
     * @param searchKey 关键字
     * @return 量表中心信息
     */
    List<ScaleCenterEntity> queryScaleCenterByNameAndPinyin(Integer roleId, String searchKey);

    /**
     * 量表测评——根据分类编码查询量表列表
     *
     * @param categoryCode 分类编码
     * @return 分类关联量表VO类
     */
    List<ScaleSimpleVO> queryScaleCenterByCategoryCode(String categoryCode);

    /**
     * 根据量表中心ID查询量表详情
     *
     * @param scaleCenterId 量表中心ID
     * @return 量表详情VO类
     */
    ScaleCenterVO queryScaleCenterDetailByScaleCenterId(Long scaleCenterId);

    /**
     * 量表测评——根据关键字搜索量表（通过量表名称、拼音、首字母、主题进行搜索）
     *
     * @param roleId 角色ID
     * @param searchKey 关键字
     * @return 量表记录
     */
    List<ScaleSimpleVO> searchScaleCenterBySearchKey(Integer roleId, String searchKey);

    /**
     * 根据科室ID搜索关联量表数据（医生端配置）
     *
     * @param departmentId 科室ID
     * @return 量表记录
     */
    List<ScaleSimpleVO> searchScaleCenterByDepartmentId(Long departmentId);

    /**
     * 根据科室Id批量查询量表信息
     *
     * @param departmentIdList
     * @return
     */
    Map<Long, List<ScaleSimpleVO>> queryScaleSimpleVOMapByDepartmentIdList(List<Long> departmentIdList);

    /**
     * 根据量表中心ID查询关联科室ID
     *
     * @param scaleCenterIdList 量表中心ID列表
     * @return 量表中心ID关联唯一科室ID
     */
    Map<Long, List<Long>> queryDepartmentIdByScaleCenterIds(List<Long> scaleCenterIdList);

    /**
     * 根据量表中心ID查询量表记录
     *
     * @param scaleCenterIdList 量表中心ID列表
     * @param scaleCenterStatus 量表中心量表状态
     * @return 量表记录
     */
    List<ScaleSimpleVO> queryScaleSimpleListByIds(List<Long> scaleCenterIdList, Integer scaleCenterStatus);

    /**
     * 根据发送人类型和用户中心ID查询发送记录列表
     *
     * @param appType 端，参考AccountTypeEnum
     * @param ucUserId 用户中心ID
     * @return 量表记录
     */
    List<ScaleSimpleVO> queryScaleCenterSendListByUserTypeAndUcUserId(Integer appType, Long ucUserId);

    /**
     * 根据量表类型和量表ID查询量表记录
     *
     * @param scaleType 量表类型 ScaleCenterTypeEnum
     * @param scaleId 量表ID（不是量表中心ID）
     * @return 量表记录
     */
    ScaleSimpleVO queryScaleSimpleByScaleTypeAndScaleId(Integer scaleType, Long scaleId);

    /**
     * 根据医患关系、量表中心ID查询最近一次发送量表记录
     *
     * @param scaleCenterBaseParam 量表基本参数
     * @return 量表发送记录
     */
    List<ScaleCenterSendVO> queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation(ScaleCenterBaseParam scaleCenterBaseParam);

    /**
     * 推送量表中心量表（生成推送记录）
     *
     * @param scaleCenterSendVO 量表中心发送VO类
     * @return 量表中心发送记录VO类
     */
    ScaleCenterSendRecordVO pushScaleCenter(ScaleCenterSendVO scaleCenterSendVO);

    /**
     * 根据ID查询量表中心关联发送记录
     *
     * @param id
     * @return
     */
    ScaleCenterSendRecordVO queryScaleCenterSendById(Long id);

    /**
     * 根据结果ID列表查询量表中心关联结果记录
     *
     * @param resultIdList
     * @return
     */
    List<ScaleCenterResultVO> queryScaleCenterResultByResultIds(List<Long> resultIdList);

    /**
     * 根据填写人名称和首字母拼音查询量表中心关联结果记录
     *
     * @param keyStr
     * @return
     */
    List<ScaleCenterResultVO> queryScaleCenterResultByNameAndFirstPinyin(String keyStr);

    /**
     * 根据量表模板ID和对应的量表类型查询对应的量表信息
     *
     * @param scaleCenterBaseParam 基本查询参数
     * @return 量表记录
     */
    List<ScaleSimpleVO> queryScaleCenterByScaleTypeAndScaleIdList(ScaleCenterBaseParam scaleCenterBaseParam);

    /**
     * 根据医患关系查找填写记录
     *
     * @param scaleCenterResultPageRequest
     * @return
     */
    PageResult<ScaleCenterResultVO> queryScaleCenterResultPageByUcPatientIdAndUcDoctorId(ScaleCenterResultPageRequest scaleCenterResultPageRequest);

    /**
     * 回填修改量表结果就诊人信息
     *
     * @param updateScaleResultProfileDTO
     */
    void updateScaleCenterResultProfileInfo(UpdateScaleResultProfileDTO updateScaleResultProfileDTO);

    /**
     * 导入量表模板
     *
     * @param importScaleCenterTemplateVOList
     * @return
     */
    void importScaleCenterTemplateExcel(List<ImportScaleCenterTemplateVO> importScaleCenterTemplateVOList);

    /**
     * 导入量表
     *
     * @param importScaleCenterVOList
     * @return
     */
    void importScaleCenterExcel(List<ImportScaleCenterVO> importScaleCenterVOList);

    /**
     * 导入量表分类
     *
     * @param importScaleCenterCategoryVOList
     * @return
     */
    void importScaleCenterCategoryExcel(List<ImportScaleCenterCategoryVO> importScaleCenterCategoryVOList);

    /**
     * 导入量表科室
     *
     * @param importScaleCenterDepartmentVOList
     * @return
     */
    void importScaleCenterDepartmentExcel(List<ImportScaleCenterDepartmentVO> importScaleCenterDepartmentVOList);

    /**
     * 导入量表推送药品
     *
     * @param importScaleCenterPushDrugVOList
     * @return
     */
    void importScaleCenterPushDrugExcel(List<ImportScaleCenterPushDrugVO> importScaleCenterPushDrugVOList);

    /**
     * 导入量表推送药品设置
     *
     * @param importScaleCenterDrugSettingVOList
     * @return
     */
    void importScaleCenterDrugSettingExcel(List<ImportScaleCenterDrugSettingVO> importScaleCenterDrugSettingVOList);
}
