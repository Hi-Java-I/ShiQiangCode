package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.BsUserDoctorEntity;
import com.drstrong.health.user.vo.BsUserDoctorVO;

import java.util.List;

/**
 * @author liping
 * @since 2022/5/24
 */
public interface BsUserDoctorDao extends BaseMapper<BsUserDoctorEntity> {

    BsUserDoctorEntity selectByDoctorIdAndUdStatus(Long doctorId, Integer udStatus);

    List<BsUserDoctorEntity> selectByDoctorIdListAndUdStatus(List<Long> doctorIdList, Integer udStatus);

    List<BsUserDoctorVO> queryBdInfoByDoctorIdListAndUdStatus(List<Long> doctorIdList, Integer udStatus);

}
