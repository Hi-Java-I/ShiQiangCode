package com.naiterui.ehp.bs.patient.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.PatientBannerInfoReq;
import com.drstrong.health.common.request.SavePatientBannerInfoReq;
import com.drstrong.health.common.response.PatientBannerInfoVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.patient.domain.BannerInfoEntity;
import com.naiterui.ehp.bs.patient.mapper.BannerInfoEntityMapper;
import com.naiterui.ehp.bs.patient.service.BannerInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description BannerInfoServiceImpl
 * @since 2025/8/4
 */
@Slf4j
@Service
public class BannerInfoServiceImpl extends ServiceImpl<BannerInfoEntityMapper, BannerInfoEntity> implements BannerInfoService {

    /**
     * 保存/更新
     *
     * @param savePatientBannerInfoReq
     */
    @Override
    @Transactional
    public void saveOrUpdateBannerInfo(SavePatientBannerInfoReq savePatientBannerInfoReq) {
        log.info("invoke BannerInfoServiceImpl.saveOrUpdateBannerInfo,savePatientBannerInfoReq:{}", JSON.toJSONString(savePatientBannerInfoReq));
        Boolean updateFlag = Objects.nonNull(savePatientBannerInfoReq.getId());
        BannerInfoEntity bannerInfoEntity = BeanUtil.copyProperties(savePatientBannerInfoReq, BannerInfoEntity.class);
        bannerInfoEntity.setChangedAt(LocalDateTime.now());
        bannerInfoEntity.setChangedBy(savePatientBannerInfoReq.getOperateUcId());
        if (savePatientBannerInfoReq.getStartTime().isAfter(savePatientBannerInfoReq.getEndTime())) {
            throw new BusinessException("开始时间不能小于结束时间");
        }
        if (updateFlag) {
            bannerInfoEntity.setId(savePatientBannerInfoReq.getId());
        } else {
            bannerInfoEntity.setCreatedBy(savePatientBannerInfoReq.getOperateUcId());
            bannerInfoEntity.setCreatedAt(LocalDateTime.now());
        }
        this.saveOrUpdate(bannerInfoEntity);
    }

    /**
     * 获取详情
     *
     * @param id
     * @return
     */
    @Override
    public PatientBannerInfoVO detail(Long id) {
        log.info("invoke BannerInfoServiceImpl.detail,id:{}", id);
        BannerInfoEntity bannerInfoEntity = this.baseMapper.selectById(id);
        if (Objects.isNull(bannerInfoEntity)) {
            return null;
        }
        return BeanUtil.copyProperties(bannerInfoEntity, PatientBannerInfoVO.class);
    }

    /**
     * 分页查询
     *
     * @param patientBannerInfoReq
     * @return
     */
    @Override
    public PageResult<PatientBannerInfoVO> pageQueryBannerInfo(PatientBannerInfoReq patientBannerInfoReq) {
        log.info("invoke BannerInfoServiceImpl.pageQueryBannerInfo,patientBannerInfoReq:{}", JSON.toJSONString(patientBannerInfoReq));
        Page<PatientBannerInfoVO> page = new Page<>(patientBannerInfoReq.getPageNo(), patientBannerInfoReq.getPageSize());
        IPage<PatientBannerInfoVO> patientBannerInfoVOIPage = this.baseMapper.pageQueryBannerInfo(page, patientBannerInfoReq);
        List<PatientBannerInfoVO> records = patientBannerInfoVOIPage.getRecords();
        if (CollectionUtil.isEmpty(records)) {
            return new PageResult<>(Lists.newArrayList(), 0, patientBannerInfoReq.getPageSize(), patientBannerInfoReq.getPageNo());
        }
        records.forEach(s -> s.setStatus(getStatus(s)));
        return new PageResult<>(records, (int) patientBannerInfoVOIPage.getTotal(), patientBannerInfoReq.getPageSize(), patientBannerInfoReq.getPageNo());
    }

    @Override
    public List<PatientBannerInfoVO> carouselList() {
        List<BannerInfoEntity> bannerInfoEntities = this.baseMapper.selectList(new LambdaQueryWrapper<BannerInfoEntity>()
                .lt(BannerInfoEntity::getStartTime, LocalDateTime.now())
                .gt(BannerInfoEntity::getEndTime, LocalDateTime.now())
                .eq(BannerInfoEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(BannerInfoEntity::getSort));
        if (CollectionUtil.isEmpty(bannerInfoEntities)) {
            return Lists.newArrayList();
        }
        return BeanUtil.copyToList(bannerInfoEntities, PatientBannerInfoVO.class);
    }

    private Integer getStatus(PatientBannerInfoVO patientBannerInfoVO) {
        if (LocalDateTime.now().isAfter(patientBannerInfoVO.getEndTime())) {
            return 2;
        } else if (LocalDateTime.now().isBefore(patientBannerInfoVO.getStartTime())) {
            return 0;
        }
        return 1;
    }
}
