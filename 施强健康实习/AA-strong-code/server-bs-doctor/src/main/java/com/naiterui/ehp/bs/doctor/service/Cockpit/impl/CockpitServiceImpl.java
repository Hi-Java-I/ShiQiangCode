package com.naiterui.ehp.bs.doctor.service.Cockpit.impl;

import cn.strong.common.enums.CommonErrorCode;
import cn.strong.common.enums.ErrorCode;
import cn.strong.common.exception.BusinessRequestException;
import cn.strong.common.utils.Asserts;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.utils.StringUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.constants.CockpitConstants;
import com.naiterui.ehp.bs.doctor.domain.PlatformCockpitDataConfigEntity;
import com.naiterui.ehp.bs.doctor.mapper.CockpitMapper;
import com.naiterui.ehp.bs.doctor.request.cockpit.DynamicCockpit;
import com.naiterui.ehp.bs.doctor.request.cockpit.DynamicCockpitRequest;
import com.naiterui.ehp.bs.doctor.request.cockpit.StaticCockpit;
import com.naiterui.ehp.bs.doctor.request.cockpit.StaticCockpitRequest;
import com.naiterui.ehp.bs.doctor.service.Cockpit.CockpitService;
import io.swagger.models.auth.In;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 驾驶舱Service实现
 *
 * @author Gao Linhua
 */
@Service
public class CockpitServiceImpl extends ServiceImpl<CockpitMapper, PlatformCockpitDataConfigEntity> implements CockpitService {
    @Resource
    private CockpitMapper cockpitMapper;

    //添加静态、动态驾驶舱
    public void addCockpitConfig(String cockpitJson, Long paltformId, Integer type) {
        PlatformCockpitDataConfigEntity entity = new PlatformCockpitDataConfigEntity();
        entity.setDataJson(cockpitJson);
        entity.setDataType(type);
        entity.setPaltformId(paltformId);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setChangedAt(LocalDateTime.now());
        entity.setChangedBy(UserUtil.getUserId());
        entity.setCreatedBy(UserUtil.getUserId());
        cockpitMapper.insert(entity);
    }

    //获取静态驾驶舱
    @Override
    public StaticCockpit getStaticConfig(Long paltformId, Integer dataType) {
        PlatformCockpitDataConfigEntity config = getConfig(paltformId, dataType);
        if (Objects.isNull(config) || StringUtils.isEmpty(config.getDataJson())) {
            return new StaticCockpit();
        }
        return JSONObject.parseObject(config.getDataJson(), StaticCockpit.class);
    }

    //获取动态驾驶舱
    @Override
    public DynamicCockpit getDynamicConfig(Long paltformId, Integer dataType) {
        PlatformCockpitDataConfigEntity config = getConfig(paltformId, dataType);
        if (Objects.isNull(config) || StringUtils.isEmpty(config.getDataJson())) {
            return new DynamicCockpit();
        }
        return JSONObject.parseObject(config.getDataJson(), DynamicCockpit.class);
    }

    //编辑静态驾驶舱
    @Override
    public void editStaticConfig(StaticCockpitRequest cockpit, Integer dataType) {
        Asserts.notNull(cockpit.getPaltformId(),CommonErrorCode.REQUEST_PARAM_ERROR.getName());
        Asserts.notNull(dataType,CommonErrorCode.REQUEST_PARAM_ERROR.getName());
        PlatformCockpitDataConfigEntity config = getConfig(cockpit.getPaltformId(), dataType);
        if (Objects.isNull(config)) {
            this.addCockpitConfig(JSON.toJSONString(cockpit.getStaticCockpit()), cockpit.getPaltformId(), dataType);
            return;
        }
        config.setDataJson(JSON.toJSONString(cockpit.getStaticCockpit()));
        config.setChangedAt(LocalDateTime.now());
        config.setChangedBy(UserUtil.getUserId());
        cockpitMapper.updateById(config);
    }

    //编辑动态驾驶舱
    @Override
    public void editDynamicConfig(DynamicCockpitRequest cockpit, Integer dataType) {
        Asserts.notNull(cockpit.getPaltformId(),CommonErrorCode.REQUEST_PARAM_ERROR.getName());
        Asserts.notNull(dataType,CommonErrorCode.REQUEST_PARAM_ERROR.getName());
        PlatformCockpitDataConfigEntity config = getConfig(cockpit.getPaltformId(), dataType);
        if (Objects.isNull(config)) {
            this.addCockpitConfig(JSON.toJSONString(cockpit.getDynamicCockpit()), cockpit.getPaltformId(), dataType);
            return;
        }
        config.setDataJson(JSON.toJSONString(cockpit.getDynamicCockpit()));
        config.setChangedAt(LocalDateTime.now());
        config.setChangedBy(UserUtil.getUserId());
        cockpitMapper.updateById(config);
    }

    private PlatformCockpitDataConfigEntity getConfig(Long paltformId, Integer dataType) {
        LambdaQueryWrapper<PlatformCockpitDataConfigEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PlatformCockpitDataConfigEntity::getPaltformId, paltformId)
                .eq(PlatformCockpitDataConfigEntity::getDataType, dataType);
        return cockpitMapper.selectOne(wrapper);
    }
}
