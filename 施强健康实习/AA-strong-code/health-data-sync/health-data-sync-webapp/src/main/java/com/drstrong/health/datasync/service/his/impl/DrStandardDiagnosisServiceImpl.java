package com.drstrong.health.datasync.service.his.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.DrStandardDiagnosisMapper;
import com.drstrong.health.datasync.model.ehp.entity.DrStandardDiagnosisEntity;
import com.drstrong.health.datasync.service.his.DrStandardDiagnosisService;
import com.drstrong.health.datasync.service.his.remote.HisRemoteApiPlusService;
import com.drstrong.health.third.party.model.his.request.DiagnosisSyncRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 西药诊断 service impl
 *
 * @author liuqiuyi
 * @date 2023/2/8 14:53
 */
@Service
@Slf4j
public class DrStandardDiagnosisServiceImpl extends ServiceImpl<DrStandardDiagnosisMapper, DrStandardDiagnosisEntity> implements DrStandardDiagnosisService {
	@Resource
	HisRemoteApiPlusService hisRemoteApiPlusService;

	/**
	 * 诊断数据同步至 HIS
	 *
	 * @param standardDiagnosisEntity 诊断数据
	 * @author liuqiuyi
	 * @date 2023/2/8 14:56
	 */
	@Override
	public void dataSyncToHis(DrStandardDiagnosisEntity standardDiagnosisEntity) {
		if (Objects.isNull(standardDiagnosisEntity)) {
			return;
		}
		DiagnosisSyncRequest diagnosisSyncDTO = DiagnosisSyncRequest.builder()
				.diag_list_id(standardDiagnosisEntity.getId().toString())
				.diag_name(standardDiagnosisEntity.getName())
				.diag_code(StrUtil.emptyToDefault(standardDiagnosisEntity.getMainCode(), CharSequenceUtil.EMPTY) +
						StrUtil.emptyToDefault(standardDiagnosisEntity.getAttachCode(), CharSequenceUtil.EMPTY))
				.diag_type("1")
				.build();
		// 2.调用 HIS 接口
		hisRemoteApiPlusService.diagnosisSync(diagnosisSyncDTO);
	}
}
