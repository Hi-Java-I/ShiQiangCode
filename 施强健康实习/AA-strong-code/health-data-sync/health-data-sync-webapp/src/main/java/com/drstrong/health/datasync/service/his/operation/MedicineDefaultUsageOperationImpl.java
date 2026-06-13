package com.drstrong.health.datasync.service.his.operation;

import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.model.ehp.entity.MedicineDefaultUsageEntity;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.his.MedicineDefaultUsageService;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * dr_department 业务处理类
 *
 * @author liuqiuyi
 * @date 2023/2/8 14:19
 */
@Slf4j
@Service
public class MedicineDefaultUsageOperationImpl implements ICanalDataOperation<MedicineDefaultUsageEntity> {
	@Resource
	MedicineDefaultUsageService medicineDefaultUsageService;

	/**
	 * 要关注的表名,这里指要接收哪张表的 binlog
	 *
	 * @return 表名
	 * @author liuqiuyi
	 * @date 2022/11/11 14:43
	 */
	@Override
	public String operationTableName() {
		return "p_medicine_default_usage";
	}

	/**
	 * 标识当前的业务场景,用于区分同一张表但不同业务的处理需求
	 *
	 * @return 表名
	 * @author liuqiuyi
	 * @date 2022/11/11 14:43
	 */
	@Override
	public String businessUniqueType() {
		return BaseConstant.HIS_DATA_SYNC;
	}

	/**
	 * 数据转换
	 *
	 * @param data 原始数据
	 * @return 转换后的数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	@Override
	public List<MedicineDefaultUsageEntity> conver(List<?> data) {
		return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<MedicineDefaultUsageEntity>>() {
		});
	}

	/**
	 * 执行插入操作
	 *
	 * @param data 表数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	@Override
	public void doInsert(List<MedicineDefaultUsageEntity> data) {
		data.forEach(medicineDefaultUsageEntity -> {
			Integer id = medicineDefaultUsageEntity.getId();
			// 1.根据主键反查一次
			medicineDefaultUsageEntity = medicineDefaultUsageService.getById(id);
			if (Objects.isNull(medicineDefaultUsageEntity)) {
				log.error("频次信息未查询到,可能已经被删除,Id为:{}", id);
				return;
			}
			// 2.同步到 HIS
			medicineDefaultUsageService.dataSyncToHis(medicineDefaultUsageEntity);
		});
	}

	/**
	 * 执行更新操作
	 *
	 * @param data 表数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	@Override
	public void doUpdate(List<MedicineDefaultUsageEntity> data) {
		doInsert(data);
	}

	/**
	 * 执行删除操作
	 *
	 * @param data 表数据
	 * @author liuqiuyi
	 * @date 2022/11/11 14:44
	 */
	@Override
	public void doDelete(List<MedicineDefaultUsageEntity> data) {
		log.info("{} 表的删除操作暂不处理！", operationTableName());
	}
}
