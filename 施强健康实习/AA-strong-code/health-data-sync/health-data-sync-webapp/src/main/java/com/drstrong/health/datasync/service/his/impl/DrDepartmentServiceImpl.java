package com.drstrong.health.datasync.service.his.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.DrDepartmentMapper;
import com.drstrong.health.datasync.model.ehp.entity.DrDepartmentEntity;
import com.drstrong.health.datasync.service.his.DrDepartmentService;
import com.drstrong.health.datasync.service.his.remote.HisRemoteApiPlusService;
import com.drstrong.health.third.party.model.his.request.DepartmentSyncRequest;
import com.drstrong.health.third.party.remote.api.his.HisRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2023/2/8 16:14
 */
@Slf4j
@Service
public class DrDepartmentServiceImpl extends ServiceImpl<DrDepartmentMapper, DrDepartmentEntity> implements DrDepartmentService {
	@Resource
	HisRemoteApiPlusService hisRemoteApiPlusService;

	/**
	 * 同步部门信息到 HIS
	 *
	 * @param departmentEntity 部门信息
	 * @author liuqiuyi
	 * @date 2023/2/8 16:15
	 */
	@Override
	public void dataSyncToHis(DrDepartmentEntity departmentEntity) {
		if (Objects.isNull(departmentEntity)) {
			return;
		}
		DepartmentSyncRequest departmentSyncDTO = DepartmentSyncRequest.builder()
				.dept_id(departmentEntity.getId().toString())
				.dept_name(departmentEntity.getName())
				.build();
		// 调用 HIS 接口
		hisRemoteApiPlusService.departmentSync(departmentSyncDTO);
	}
}
