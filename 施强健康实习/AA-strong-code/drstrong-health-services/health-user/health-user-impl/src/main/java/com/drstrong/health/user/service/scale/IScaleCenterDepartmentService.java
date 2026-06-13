package com.drstrong.health.user.service.scale;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.scale.ScaleCenterDepartmentEntity;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/16 14:49
 * @ClassName: IScaleCenterDepartmentService
 * @Description : 量表中心关联科室Service
 */
public interface IScaleCenterDepartmentService extends IService<ScaleCenterDepartmentEntity> {

    /**
     * 根据科室ID查询科室关联量表ID（按照各端区分）
     *
     * @param appType 各端
     * @param departmentId 科室ID
     * @return 关联量表记录
     */
    List<ScaleCenterDepartmentEntity> queryScaleCenterDepartmentByAppTypeAndDepartmentId(Integer appType, Long departmentId);

    /**
     * 根据科室ID查询科室关联量表ID（按照各端区分）
     *
     * @param appType 各端
     * @param departmentIdList 科室ID
     * @return 关联量表记录
     */
    List<ScaleCenterDepartmentEntity> queryScaleCenterDepartmentByAppTypeAndDepartmentIdList(Integer appType, List<Long> departmentIdList);

    /**
     * 查询所有科室信息（按照各端区分）
     *
     * @param appType 各端
     * @return 关联科室记录
     */
    List<ScaleCenterDepartmentEntity> queryAllScaleCenterDepartmentByAppType(Integer appType);

    /**
     * 根据量表中心ID查询关联科室
     *
     * @param appType 各端
     * @param scaleCenterIdLis 量表中心ID列表
     * @return 关联科室记录
     */
    List<ScaleCenterDepartmentEntity> queryDepartmentByAppTypeAndScaleCenterIds(Integer appType, List<Long> scaleCenterIdLis);
}
