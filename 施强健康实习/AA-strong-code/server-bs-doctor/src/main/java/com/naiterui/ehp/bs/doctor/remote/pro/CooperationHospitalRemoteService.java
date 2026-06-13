package com.naiterui.ehp.bs.doctor.remote.pro;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.cooperation.hospital.enums.CooperativeStatusEnum;
import com.drstrong.health.cooperation.hospital.model.bo.CooperationHospitalInfoBO;
import com.drstrong.health.cooperation.hospital.remote.api.CooperationHospitalRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 合作医院远程接口调用封装
 *
 * @author liuqiuyi
 * @date 2022/3/30 14:37
 */
@Slf4j
@Service
public class CooperationHospitalRemoteService {

	@Resource
	private CooperationHospitalRemoteApi cooperationHospitalRemoteApi;

	/**
	 * 校验是否为合作医院
	 * <p> 需要满足:是合作医院\科室,合作状态已经开始 </>
	 *
	 * @author liuqiuyi
	 * @date 2022/3/30 14:38
	 */
	public Boolean checkIsCooperationHospital(Integer hospitalId, Integer departmentId) {
		CooperationHospitalInfoBO infoBO = getCooperationHospital(hospitalId, departmentId);
		if (Objects.isNull(infoBO)) {
			return Boolean.FALSE;
		}
		return infoBO.getCooperativeFlag() && Objects.equals(infoBO.getCooperativeStatus(), CooperativeStatusEnum.OPEN.getCode());
	}

	/**
	 * 获取合作医院的信息
	 *
	 * @author liuqiuyi
	 * @date 2022/4/11 21:41
	 */
	public CooperationHospitalInfoBO getCooperationHospital(Integer hospitalId, Integer departmentId) {
		if (Objects.isNull(hospitalId)) {
			log.info("invoke cooperationHospital checkIsCooperationHospital() param is null");
			return null;
		}
		Long convertDepartmentId = Objects.isNull(departmentId) ? null : Long.valueOf(departmentId);
		try {
			Result<CooperationHospitalInfoBO> hospitalInfoBoResult = cooperationHospitalRemoteApi.checkIsCooperationHospital(Long.valueOf(hospitalId), convertDepartmentId);
			log.info("invoke cooperationHospital checkIsCooperationHospital(),params:{},{},result:{}", hospitalId, convertDepartmentId, hospitalInfoBoResult);
			if (Objects.isNull(hospitalInfoBoResult) || !hospitalInfoBoResult.isSuccess() || Objects.isNull(hospitalInfoBoResult.getData())) {
				return null;
			}
			return hospitalInfoBoResult.getData();
		} catch (Exception e) {
			log.error("invoke cooperationHospital checkIsCooperationHospital() an error occurred,params:{},{}", hospitalId, convertDepartmentId, e);
			return null;
		}
	}

	/**
	 * 校验合作医院是否开启预约挂号开关
	 * <p> 需要满足:是合作医院\科室,合作状态已经开始 </>
	 * @author liping
	 * @date 2023-08-25
	 */
	public Boolean checkIsStartReserve(Integer hospitalId, Integer departmentId) {
		if (Objects.isNull(hospitalId) || Objects.isNull(departmentId)) {
			log.info("invoke cooperationHospital checkIsStartReserve() param is null");
			return Boolean.FALSE;
		}
		try {
			Result<Boolean> result = cooperationHospitalRemoteApi.checkIsStartReserve(Long.valueOf(hospitalId), Long.valueOf(departmentId));
			log.info("invoke cooperationHospital checkIsStartReserve(),params:{},{},result:{}", hospitalId, departmentId, result);
			if (Objects.isNull(result) || !result.isSuccess() || Objects.isNull(result.getData())) {
				return Boolean.FALSE;
			}
			return result.getData();
		} catch (Exception e) {
			log.error("invoke cooperationHospital checkIsStartReserve() an error occurred,params:{},{}", hospitalId, departmentId, e);
			return Boolean.FALSE;
		}
	}

}
