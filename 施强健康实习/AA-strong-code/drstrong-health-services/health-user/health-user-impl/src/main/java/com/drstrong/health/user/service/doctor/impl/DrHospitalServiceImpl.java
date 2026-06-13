package com.drstrong.health.user.service.doctor.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.user.dao.DrHospitalDao;
import com.drstrong.health.user.dto.response.HospitalResponse;
import com.drstrong.health.user.entity.DrHospitalEntity;
import com.drstrong.health.user.service.doctor.IDrHospitalService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <p>
 * 医院表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-24
 */
@Service
public class DrHospitalServiceImpl extends ServiceImpl<DrHospitalDao, DrHospitalEntity> implements IDrHospitalService {

    @Override
    public String getHospitalNameById(Integer id) {
        Ensure.that(id).isNotNull().orThrowParameterException("id参数不能为空！");
        return Optional.ofNullable(getBaseMapper()).map(x -> x.getHospitalNameById(id)).orElse(CharSequenceUtil.EMPTY);
    }

    @Override
    public List<DrHospitalEntity> getHospitalNameByIds(List<Integer> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return Optional.ofNullable(getBaseMapper()).map(x -> x.getHospitalNameByIds(ids)).orElse(Collections.emptyList());
    }

    @Override
    public List<HospitalResponse> getByIds(List<Integer> hospitalIds) {
        if (CollUtil.isEmpty(hospitalIds)) {
            return Collections.emptyList();
        }
        List<HospitalResponse> collect = getHospitalNameByIds(hospitalIds).stream().map(i -> {
            HospitalResponse hospitalResponse = new HospitalResponse();
            hospitalResponse.setId(i.getId());
            hospitalResponse.setHospitalName(i.getName());
            return hospitalResponse;
        }).collect(Collectors.toList());
        return collect;
    }
}
