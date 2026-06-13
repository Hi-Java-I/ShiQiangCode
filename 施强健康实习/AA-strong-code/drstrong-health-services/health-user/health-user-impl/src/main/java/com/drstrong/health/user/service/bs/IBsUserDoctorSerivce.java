package com.drstrong.health.user.service.bs;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.BsUserDoctorEntity;
import com.drstrong.health.user.entity.BsUserInfoEntity;
import com.drstrong.health.user.vo.BsUserDoctorVO;

import java.util.Collection;
import java.util.List;

/**
 * @author liping
 * @since 2022/5/24
 */
public interface IBsUserDoctorSerivce extends IService<BsUserDoctorEntity> {

    BsUserDoctorEntity selectByDoctorIdAndUdStatus(Long doctorId, Integer udStatus);

    List<BsUserDoctorEntity> selectByDoctorIdListAndUdStatus(List<Long> doctorIdList, Integer udStatus);

    List<BsUserDoctorVO> queryBdInfoByDoctorIdListAndUdStatus(List<Long> doctorIdList, Integer udStatus);

    BsUserDoctorEntity selectByDoctorId(Long id);
}
