package com.naiterui.ehp.bs.cms.modules.hospital.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.modules.common.entity.Hospital;
import com.naiterui.ehp.bs.cms.modules.common.mapper.HospitalMapper;
import com.naiterui.ehp.bs.cms.modules.hospital.service.HospitalService;
import com.naiterui.ehp.bs.cms.modules.hospital.vo.HospitalSourceVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/4/24 17:33
 */
@Slf4j
@Service
public class HospitalServiceImpl extends ServiceImpl<HospitalMapper, Hospital> implements HospitalService {

    /**
     * 根据id查询
     *
     * @param id
     * @author liuqiuyi
     * @date 2023/4/24 17:37
     */
    @Override
    public HospitalVO queryById(Long id) {
        if (Objects.isNull(id)) {
            throw new BusinessException("参数不能为空");
        }
        Hospital hospital = baseMapper.queryById(id);
        if (Objects.isNull(hospital)) {
            return null;
        }
        return BeanUtil.copyProperties(hospital, HospitalVO.class);
    }

    /**
     * 根据id查询
     *
     * @param ids
     * @author liuqiuyi
     * @date 2024/2/20 16:47
     */
    @Override
    public List<HospitalVO> listHospitalByIds(Set<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            log.error("查询医院信息的入参为空，不处理");
            return Lists.newArrayList();
        }
        List<Hospital> hospitalList = baseMapper.listHospitalByIds(ids);
        if (CollectionUtil.isEmpty(hospitalList)) {
            return Lists.newArrayList();
        }
        return BeanUtil.copyToList(hospitalList, HospitalVO.class);
    }

    @Override
    public HospitalSourceVo queryByHospitalId(Long hospId) {
        if (Objects.isNull(hospId)) {
            throw new BusinessException("参数不能为空");
        }
        Hospital hospital = baseMapper.queryById(hospId);
        if (Objects.isNull(hospital) || OtherContants.YES.equals(hospital.getHide())) {
            return null;
        }
        return BeanUtil.copyProperties(hospital, HospitalSourceVo.class);
    }

    @Override
    public List<HospitalVO> queryHospitalConfigByIdsAndType(Set<Long> ids, String type) {
        if (CollectionUtil.isEmpty(ids)) {
            return Lists.newArrayList();
        }
        List<Hospital> hospitalList = baseMapper.queryHospitalConfigByIdsAndType(ids, type);
        if (CollectionUtil.isEmpty(hospitalList)) {
            return Lists.newArrayList();
        }
        return BeanUtil.copyToList(hospitalList, HospitalVO.class);
    }
}
