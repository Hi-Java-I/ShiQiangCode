package com.drstrong.health.user.service.doctor.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.user.entity.DrDepartmentEntity;
import com.drstrong.health.user.dao.DrDepartmentDao;
import com.drstrong.health.user.service.doctor.IDrDepartmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <p>
 * 医生部门数据字典，暂时没有管理后台，后续会增加管理。-周培培 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-07
 */
@Service
public class DrDepartmentServiceImpl extends ServiceImpl<DrDepartmentDao, DrDepartmentEntity> implements IDrDepartmentService {

    @Override
    public String getNameById(Integer id) {
        DrDepartmentEntity department = getBaseMapper().selectById(id);
        return Optional.ofNullable(department).map(DrDepartmentEntity::getName).orElse(StringUtils.EMPTY);
    }

    @Override
    public Map<Long, String> selectNameMapByIdList(List<Long> idList) {
        if (CollectionUtil.isEmpty(idList)) {
            return Maps.newHashMap();
        }
        List<DrDepartmentEntity> drDepartmentEntityList = getBaseMapper().selectBatchIds(idList);
        return drDepartmentEntityList.stream()
                .filter(d -> ObjectUtil.equals(true, d.getAvailable()))
                .collect(Collectors.toMap(
                        entity -> Long.valueOf(entity.getId()),
                        entity -> StringUtils.defaultString(entity.getName()),
                        (existing, replacement) -> existing
                ));
    }

}
