package com.drstrong.health.user.service.doctor;

import com.drstrong.health.user.entity.DrDepartmentEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 医生部门数据字典，暂时没有管理后台，后续会增加管理。-周培培 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-07
 */
public interface IDrDepartmentService extends IService<DrDepartmentEntity> {

    String getNameById(Integer id);

    Map<Long, String> selectNameMapByIdList(List<Long> idList);
}
