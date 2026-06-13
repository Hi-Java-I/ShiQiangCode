package com.drstrong.health.user.service.ucenter;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.UcLaborRelationsEntity;

import java.util.List;
import java.util.Map;

public interface IUcLaborRelationsService extends IService<UcLaborRelationsEntity> {

    UcLaborRelationsEntity getByUcUserId(Long ucUserId);

    Map<Long, Integer> getLaborStatusByUcUserIds(List<Long> ucUserIds);

}
