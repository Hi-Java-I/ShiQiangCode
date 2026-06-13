package com.drstrong.health.datasync.service.his;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.MedicineDefaultUsageEntity;

public interface MedicineDefaultUsageService extends IService<MedicineDefaultUsageEntity> {
	/**
	 * 频次信息同步到 HIS
	 *
	 * @param medicineDefaultUsageEntity 频次信息
	 * @author liuqiuyi
	 * @date 2023/2/8 16:30
	 */
	void dataSyncToHis(MedicineDefaultUsageEntity medicineDefaultUsageEntity);

	/**
	 * 根据 skuId 查询用法用量
	 * <p/>有可能为空,线上就是存在不配置的情况
	 *
	 * @author liuqiuyi
	 * @date 2024/1/30 10:28
	 */
	MedicineDefaultUsageEntity queryBySkuId(Long skuId);
}
