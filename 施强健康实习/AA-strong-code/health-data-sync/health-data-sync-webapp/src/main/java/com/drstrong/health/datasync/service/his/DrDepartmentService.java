package com.drstrong.health.datasync.service.his;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.DrDepartmentEntity;

public interface DrDepartmentService extends IService<DrDepartmentEntity> {
	/**
	 * 同步部门信息到 HIS
	 *
	 * @param departmentEntity 部门信息
	 * @author liuqiuyi
	 * @date 2023/2/8 16:15
	 */
	void dataSyncToHis(DrDepartmentEntity departmentEntity);
}
