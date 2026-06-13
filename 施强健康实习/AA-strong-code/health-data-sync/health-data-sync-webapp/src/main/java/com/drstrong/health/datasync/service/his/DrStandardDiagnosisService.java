package com.drstrong.health.datasync.service.his;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.DrStandardDiagnosisEntity;

public interface DrStandardDiagnosisService extends IService<DrStandardDiagnosisEntity> {
	/**
	 * 诊断数据同步至 HIS
	 *
	 * @param standardDiagnosisEntity 诊断数据
	 * @author liuqiuyi
	 * @date 2023/2/8 14:56
	 */
	void dataSyncToHis(DrStandardDiagnosisEntity standardDiagnosisEntity);
}
