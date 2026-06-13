package com.drstrong.health.user.service.doctor;

import com.drstrong.health.user.dto.response.HospitalResponse;
import com.drstrong.health.user.entity.DrHospitalEntity;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 医院表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-24
 */
public interface IDrHospitalService extends IService<DrHospitalEntity> {

    String getHospitalNameById(Integer id);

    List<DrHospitalEntity> getHospitalNameByIds(List<Integer> ids);


    List<HospitalResponse> getByIds(List<Integer> hospitalIds);
}
