package com.drstrong.health.datasync.service.his.remote;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.his.request.DepartmentSyncRequest;
import com.drstrong.health.third.party.model.his.request.DiagnosisSyncRequest;
import com.drstrong.health.third.party.model.his.request.DrugSyncRequest;
import com.drstrong.health.third.party.model.his.request.FrequencySyncRequest;
import com.drstrong.health.third.party.remote.api.his.HisRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.function.Function;

/**
 * HIS 远程接口调用封装
 *
 * @author liuqiuyi
 * @date 2023/2/8 17:52
 */
@Slf4j
@Service
public class HisRemoteApiPlusService {
	@Resource
	HisRemoteApi hisRemoteApi;

	/**
	 * 药品信息同步
	 *
	 * @author liuqiuyi
	 * @date 2023/2/12 14:26
	 */
	public void drugSync(DrugSyncRequest drugSyncDTO) {
		execute(param -> hisRemoteApi.drugSync(param), drugSyncDTO);
	}

	/**
	 * 部门信息同步
	 *
	 * @author liuqiuyi
	 * @date 2023/2/12 14:26
	 */
	public void departmentSync(DepartmentSyncRequest departmentSyncDTO) {
		execute(param -> hisRemoteApi.departmentSync(param), departmentSyncDTO);
	}

	/**
	 * 诊断信息同步
	 *
	 * @author liuqiuyi
	 * @date 2023/2/12 14:26
	 */
	public void diagnosisSync(DiagnosisSyncRequest diagnosisSyncDTO) {
		execute(param -> hisRemoteApi.diagnosisSync(param), diagnosisSyncDTO);
	}

	/**
	 * 频次信息同步
	 *
	 * @author liuqiuyi
	 * @date 2023/2/12 14:26
	 */
	public void frequencySync(FrequencySyncRequest frequencySyncDTO) {
		execute(param -> hisRemoteApi.frequencySync(param), frequencySyncDTO);
	}

	public <T, R> R execute(Function<T, Result<R>> function, T hisApiCommonDTO) {
		Result<R> result;
		try {
			result = function.apply(hisApiCommonDTO);
		} catch (Exception e) {
			log.error("通过三方服务调用HIS接口出错,请求的参数为:{},异常信息为:{}", JSONUtil.toJsonStr(hisApiCommonDTO), e);
			throw e;
		}
		if (Objects.isNull(result) || !result.isSuccess()) {
			log.error("通过三方服务调用HIS接口,返回失败,请求的参数为:{},返回值为:{}", JSONUtil.toJsonStr(hisApiCommonDTO), JSONUtil.toJsonStr(result));
			throw new BusinessException("通过三方服务调用HIS接口失败!");
		}
		return result.getData();
	}
}
