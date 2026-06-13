package com.naiterui.ehp.bs.doctor.service.Cockpit;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.doctor.domain.PlatformCockpitDataConfigEntity;
import com.naiterui.ehp.bs.doctor.request.cockpit.DynamicCockpit;
import com.naiterui.ehp.bs.doctor.request.cockpit.DynamicCockpitRequest;
import com.naiterui.ehp.bs.doctor.request.cockpit.StaticCockpit;
import com.naiterui.ehp.bs.doctor.request.cockpit.StaticCockpitRequest;

/**
 *驾驶舱Service
 * @author Gao Linhua
 */
public interface CockpitService extends IService<PlatformCockpitDataConfigEntity> {

    //根据平台ID和是静态还是动态驾驶舱 查询配置项
    StaticCockpit getStaticConfig(Long paltformId, Integer dataType);

    DynamicCockpit getDynamicConfig(Long paltformId, Integer dataType);

    //编辑配置项
    void editStaticConfig(StaticCockpitRequest cockpit, Integer dataType);

    void editDynamicConfig(DynamicCockpitRequest cockpit, Integer dataType);
}