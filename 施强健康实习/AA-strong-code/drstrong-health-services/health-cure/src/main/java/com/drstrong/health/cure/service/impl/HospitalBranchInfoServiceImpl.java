package com.drstrong.health.cure.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.strong.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.cure.HospitalBranchInfoDTO;
import com.drstrong.health.common.response.cure.HospitalBranchInfoResponse;
import com.drstrong.health.cure.entity.HospitalBranchInfoEntity;
import com.drstrong.health.cure.mapper.HospitalBranchInfoMapper;
import com.drstrong.health.cure.service.HospitalBranchInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2024/12/21 15:01
 */
@Service
@Slf4j
public class HospitalBranchInfoServiceImpl extends ServiceImpl<HospitalBranchInfoMapper, HospitalBranchInfoEntity> implements HospitalBranchInfoService {

    @Override
    public List<HospitalBranchInfoResponse> list(HospitalBranchInfoDTO dto) {
        Wrapper<HospitalBranchInfoEntity> queryWrapper = Wrappers.<HospitalBranchInfoEntity>lambdaQuery()
                .eq(Objects.nonNull(dto.getId()), HospitalBranchInfoEntity::getId, dto.getId())
                .eq(Objects.nonNull(dto.getHospitalId()), HospitalBranchInfoEntity::getHospitalId, dto.getHospitalId())
                .in(CollectionUtils.isNotEmpty(dto.getHospitalIds()), HospitalBranchInfoEntity::getHospitalId, dto.getHospitalIds())
                .like(StrUtil.isNotBlank(dto.getHospitalName()), HospitalBranchInfoEntity::getHospitalName, dto.getHospitalName())
                .like(StrUtil.isNotBlank(dto.getSubBranchName()), HospitalBranchInfoEntity::getSubBranchName, dto.getSubBranchName())
                .eq(StrUtil.isNotBlank(dto.getSubBranchId()), HospitalBranchInfoEntity::getSubBranchId, dto.getSubBranchId())
                .eq(Objects.nonNull(dto.getWhetherEnable()), HospitalBranchInfoEntity::getWhetherEnable, dto.getWhetherEnable())
                .eq(HospitalBranchInfoEntity::getDeleteFlag, Boolean.FALSE);
        List<HospitalBranchInfoEntity> hospitalBranchInfoEntities = this.baseMapper.selectList(queryWrapper);
        return listPoToResponse(hospitalBranchInfoEntities);

    }

    private List<HospitalBranchInfoResponse> listPoToResponse(List<HospitalBranchInfoEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(i -> {
            HospitalBranchInfoResponse response = new HospitalBranchInfoResponse();
            BeanUtils.copyProperties(i, response);
            return response;
        }).collect(Collectors.toList());
    }
}
