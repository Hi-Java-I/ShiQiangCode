package com.drstrong.health.user.service.bs.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.dao.BsUserDoctorDao;
import com.drstrong.health.user.dto.StaffInfoDTO;
import com.drstrong.health.user.entity.BsUserDoctorEntity;
import com.drstrong.health.user.entity.BsUserInfoEntity;
import com.drstrong.health.user.service.bs.IBsUserDoctorSerivce;
import com.drstrong.health.user.service.erp.IErpService;
import com.drstrong.health.user.vo.BsUserDoctorVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liping
 * @since 2022/5/24
 */
@Service
public class BsUserDoctorSerivceImpl extends ServiceImpl<BsUserDoctorDao, BsUserDoctorEntity> implements IBsUserDoctorSerivce {

    @Resource
    private IErpService erpService;

    @Override
    public BsUserDoctorEntity selectByDoctorIdAndUdStatus(Long doctorId, Integer udStatus) {
        return getBaseMapper().selectByDoctorIdAndUdStatus(doctorId, udStatus);
    }

    @Override
    public List<BsUserDoctorEntity> selectByDoctorIdListAndUdStatus(List<Long> doctorIdList, Integer udStatus) {
        return getBaseMapper().selectByDoctorIdListAndUdStatus(doctorIdList, udStatus);
    }

    @Override
    public List<BsUserDoctorVO> queryBdInfoByDoctorIdListAndUdStatus(List<Long> doctorIdList, Integer udStatus) {
        List<BsUserDoctorVO> userDoctorList = getBaseMapper().queryBdInfoByDoctorIdListAndUdStatus(doctorIdList, udStatus);
        if (CollUtil.isEmpty(userDoctorList)) {
            return Collections.emptyList();
        }
        List<String> erpIds = userDoctorList.stream().map(BsUserDoctorVO::getErpId).collect(Collectors.toList());
        Map<String, StaffInfoDTO> staffInfoDTOMap = erpService.baseInfoList(erpIds);
        userDoctorList.forEach(bsUserDoctorVO -> {
            StaffInfoDTO staffInfoDTO = staffInfoDTOMap.getOrDefault(bsUserDoctorVO.getErpId(), new StaffInfoDTO());
            bsUserDoctorVO.setAreaId(staffInfoDTO.getMajorAreaId());
            bsUserDoctorVO.setAreaName(staffInfoDTO.getMajorAreaName());
            bsUserDoctorVO.setDeptId(staffInfoDTO.getDptId());
            bsUserDoctorVO.setDeptName(staffInfoDTO.getDptName());
            bsUserDoctorVO.setBdName(staffInfoDTO.getTrueName());
        });
        return userDoctorList;
    }

    @Override
    public BsUserDoctorEntity selectByDoctorId(Long id) {
        if (Objects.isNull(id)) {
            return new BsUserDoctorEntity();
        }
        LambdaQueryWrapper<BsUserDoctorEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BsUserDoctorEntity::getDoctorId, id);
        wrapper.eq(BsUserDoctorEntity::getUdStatus, 0);
        wrapper.orderByDesc(BsUserDoctorEntity::getCreatedAt);
        List<BsUserDoctorEntity> list = this.list(wrapper);
        if (CollUtil.isEmpty(list)) {
            return new BsUserDoctorEntity();
        }
        return list.get(0);
    }
}
