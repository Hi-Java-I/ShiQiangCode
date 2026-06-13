package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.controller.dataInitialization.DoctorDTO;
import com.drstrong.health.user.dto.BankCardInfoDTO;
import com.drstrong.health.user.dto.response.DoctorIdCardResponse;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.dto.response.activity.ActivityCMSDoctorResponse;
import com.drstrong.health.user.entity.DoctorEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Mars
 * @description
 * @date 2021-09-01 22:23:02
 */
@Mapper
public interface DoctorDao extends BaseMapper<DoctorEntity> {
	DoctorEntity selectByUcUserId(Long ucUserId);

	List<DoctorEntity> selectByUcUserIds(List<Long> ucUserIdList);

	List<DoctorEntity> selectByIds(List<Long> doctorIds);

	void resetUcUserData();

	void updateUcUserIdByUcUser();

    List<DoctorDTO> getList();

	List<Long> selectUcUserIDsByIds(List<Long> doctorIds);

	List<DoctorIdCardResponse> selectDoctorIdByIdCard(@Param("idCardList") List<String> idCardList);

	List<DoctorSimpleUserInfoResponse> selectDoctorSimpleUserInfoByUcUserId(@Param("ucUserIdList") List<Long> ucUserIdList);

	BankCardInfoDTO getBankCardInfo(@Param("doctorId") Long doctorId);

	List<ActivityCMSDoctorResponse> selectCMSDoctorSimpleUserInfoByUcUserIds(@Param("ucUserIdList") List<Long> ucUserIdList);

	/**
	 * 游标方式分页获取拼音为空的医生
	 */
	List<DoctorEntity> selectBatchByCursor(@Param("lastId") Long lastId, @Param("limit") Long limit);

	/**
	 * 批量更新拼音字段
	 */
	int batchUpdatePinyin(@Param("doctors") List<DoctorEntity> doctors);

	List<ActivityCMSDoctorResponse> queryDoctorByContent(@Param("content") String content);
}
