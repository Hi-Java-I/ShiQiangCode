package com.drstrong.health.datasync.service.his.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.MedicineDefaultUsageMapper;
import com.drstrong.health.datasync.model.ehp.entity.MedicineDefaultUsageEntity;
import com.drstrong.health.datasync.service.his.MedicineDefaultUsageService;
import com.drstrong.health.datasync.service.his.remote.HisRemoteApiPlusService;
import com.drstrong.health.third.party.model.his.request.FrequencySyncRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;

/**
 * @author liuqiuyi
 * @date 2023/2/8 16:26
 */
@Service
@Slf4j
public class MedicineDefaultUsageServiceImpl extends ServiceImpl<MedicineDefaultUsageMapper, MedicineDefaultUsageEntity> implements MedicineDefaultUsageService {

	public static final String FREQUENCY = "次";

	@Resource
	HisRemoteApiPlusService hisRemoteApiPlusService;

	/**
	 * 频次信息同步到 HIS
	 *
	 * @param medicineDefaultUsageEntity 频次信息
	 * @author liuqiuyi
	 * @date 2023/2/8 16:30
	 */
	@Override
	public void dataSyncToHis(MedicineDefaultUsageEntity medicineDefaultUsageEntity) {
		if (Objects.isNull(medicineDefaultUsageEntity)) {
			return;
		}
		// 1.获取频次信息
		String dosageCycle = Optional.ofNullable(medicineDefaultUsageEntity.getDosageCycle()).map(Object::toString).orElse(CharSequenceUtil.EMPTY);
		String dosageCycleUnit = StrUtil.emptyToDefault(medicineDefaultUsageEntity.getDosageCycleUnit(), CharSequenceUtil.EMPTY);
		String dosageCount = Optional.ofNullable(medicineDefaultUsageEntity.getDosageCount()).map(Object::toString).orElse(CharSequenceUtil.EMPTY);

		FrequencySyncRequest frequencySyncDTO = FrequencySyncRequest.builder()
				.frqu_id(medicineDefaultUsageEntity.getId().toString())
				.frqu_name(dosageCycle + dosageCycleUnit + dosageCount + FREQUENCY)
				.build();
		// 2.调用 HIS 接口
		hisRemoteApiPlusService.frequencySync(frequencySyncDTO);
	}

	/**
	 * 根据 skuId 查询用法用量
	 * <p/>有可能为空,线上就是存在不配置的情况
	 *
	 * @param skuId
	 * @author liuqiuyi
	 * @date 2024/1/30 10:28
	 */
	@Override
	public MedicineDefaultUsageEntity queryBySkuId(Long skuId) {
		if (Objects.isNull(skuId)) {
			return null;
		}
		return lambdaQuery().eq(MedicineDefaultUsageEntity::getSkuId, skuId).one();
	}
}
