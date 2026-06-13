package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.vo.cure.ConsultChargeGlobalVO;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.CureReConsultRemind;
import com.drstrong.health.cure.entity.DrConsultChargeGlobal;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.mapper.DrConsultChargeGlobalMapper;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.IDrConsultChargeGlobalService;

import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 医生资费全局设置表 服务实现类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-07-17
 */
@Service
@Slf4j
public class DrConsultChargeGlobalServiceImpl extends ServiceImpl<DrConsultChargeGlobalMapper, DrConsultChargeGlobal> implements IDrConsultChargeGlobalService {

    @Resource
    private ICureConsultService cureConsultService;

    @Resource
    private PatientFacade patientFacade;

    /**
     * 首次免费问诊来源
     */
    @Value("${first.cure.free.from.source:21,22,7}")
    private List<Integer> firstCureFreeFromSource;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer setByConsultChargeGlobalVO(ConsultChargeGlobalVO chargeGlobalVO) {
        DrConsultChargeGlobal consultChargeGlobalOld = selectByVO(chargeGlobalVO);
        if (consultChargeGlobalOld != null) {
            LambdaUpdateWrapper<DrConsultChargeGlobal> update = Wrappers.<DrConsultChargeGlobal>lambdaUpdate()
                    .set(chargeGlobalVO.getFirsCureFree() != null, DrConsultChargeGlobal::getFirsCureFree, chargeGlobalVO.getFirsCureFree())
                    .set(chargeGlobalVO.getDoctorAddCureFree() != null, DrConsultChargeGlobal::getDoctorAddCureFree, chargeGlobalVO.getDoctorAddCureFree())
                    .set(chargeGlobalVO.getUcDoctorId() != null, DrConsultChargeGlobal::getUcDoctorId, chargeGlobalVO.getUcDoctorId())
                    .set(DrConsultChargeGlobal::getChangedAt, LocalDateTime.now())
                    .set(chargeGlobalVO.getUcDoctorId() != null, DrConsultChargeGlobal::getChangedBy, chargeGlobalVO.getUcDoctorId())
                    .eq(DrConsultChargeGlobal::getId, consultChargeGlobalOld.getId());
            return this.update(update) ? 1 : 0;
        }
        return saveByVo(chargeGlobalVO);
    }

    @Override
    public Integer saveIfNotExist(ConsultChargeGlobalVO chargeGlobalVO) {
        DrConsultChargeGlobal consultChargeGlobalOld = selectByVO(chargeGlobalVO);
        if (consultChargeGlobalOld != null) {
            return 0;
        }
        return saveByVo(chargeGlobalVO);
    }

    private DrConsultChargeGlobal selectByVO(ConsultChargeGlobalVO chargeGlobalVO) {
        Assert.isTrue(Objects.nonNull(chargeGlobalVO.getDoctorId()) || Objects.nonNull(chargeGlobalVO.getUcDoctorId()), () -> new BusinessException("doctor Id 和 uc doctor id 都为空"));
        LambdaQueryWrapper<DrConsultChargeGlobal> wrapper = Wrappers.<DrConsultChargeGlobal>lambdaQuery()
                .eq(chargeGlobalVO.getDoctorId() != null, DrConsultChargeGlobal::getDoctorId, chargeGlobalVO.getDoctorId())
                .eq(chargeGlobalVO.getUcDoctorId() != null, DrConsultChargeGlobal::getUcDoctorId, chargeGlobalVO.getUcDoctorId())
                .orderByDesc(DrConsultChargeGlobal::getId)
                .last("limit 1");
        return baseMapper.selectOne(wrapper);
    }

    private Integer saveByVo(ConsultChargeGlobalVO chargeGlobalVO) {
        DrConsultChargeGlobal consultChargeGlobal = new DrConsultChargeGlobal();
        consultChargeGlobal.setDoctorId(chargeGlobalVO.getDoctorId() != null ? chargeGlobalVO.getDoctorId() : 0);
        consultChargeGlobal.setUcDoctorId(chargeGlobalVO.getUcDoctorId() != null ? chargeGlobalVO.getUcDoctorId() : 0);
        consultChargeGlobal.setFirsCureFree(chargeGlobalVO.getFirsCureFree());
        consultChargeGlobal.setDoctorAddCureFree(chargeGlobalVO.getDoctorAddCureFree());
        consultChargeGlobal.setCreatedBy(chargeGlobalVO.getUcDoctorId() != null ? chargeGlobalVO.getUcDoctorId() : 0);
        consultChargeGlobal.setChangedBy(chargeGlobalVO.getUcDoctorId() != null ? chargeGlobalVO.getUcDoctorId() : 0);
        consultChargeGlobal.setChangedAt(LocalDateTime.now());
        consultChargeGlobal.setCreatedAt(LocalDateTime.now());
        if (this.save(consultChargeGlobal)) {
            return 1;
        } else {
            log.error("保存失败 consultChargeGlobal:{}", consultChargeGlobal);
            throw new BusinessException("保存失败");
        }
    }

    @Override
    public ConsultChargeGlobalVO selectById(Long ucDoctorId, Long doctorId) {
        Assert.isTrue(Objects.nonNull(ucDoctorId) || Objects.nonNull(doctorId),
                ()->new BusinessException("doctor Id 和 uc doctor id 都为空"));
        ConsultChargeGlobalVO consultChargeGlobalVO = baseMapper.selectByDoctorIdAndUcDoctorId(ucDoctorId,doctorId);
        if (consultChargeGlobalVO == null){
            consultChargeGlobalVO = ConsultChargeGlobalVO.builder()
                    .doctorId(doctorId)
                    .ucDoctorId(ucDoctorId)
                    .firsCureFree(0)
                    .doctorAddCureFree(0)
                    .build();
        }
        return consultChargeGlobalVO;
    }

    @Override
    public List<ConsultChargeGlobalVO> selectByIds(List<Long> ucDoctorIds, List<Long> doctorIds) {
        Assert.isTrue(CollectionUtil.isNotEmpty(ucDoctorIds) || CollectionUtil.isNotEmpty(doctorIds),
                ()->new BusinessException("doctor Id 和 uc doctor id 都为空"));
        return baseMapper.selectByDoctorIdsAndUcDoctorIds(ucDoctorIds,ucDoctorIds);
    }


    public Boolean checkConsult(Long ucDoctorId, Long ucPatientId, Long consultId){
        if (consultId != null){
            // 判断当前问诊是否占用了首次的资源
            Wrapper<CureConsult> wrapperThis = Wrappers.<CureConsult>lambdaQuery()
                    .eq(CureConsult::getDoctorId, ucDoctorId)
                    .eq(CureConsult::getPatientId, ucPatientId)
                    .eq(CureConsult::getConsultType, ConsultTypeEnum.IMAGE_TEXT.getValue())
                    .eq(CureConsult::getDeleteFlag,false)
                    .eq(CureConsult::getCreatorType,BusinessConstant.ConsultCreatorType.PATIENT)
                    .notIn(CureConsult::getConsultStatus,BusinessConstant.ConsultStatus.FINAL_NOT_STATUS)
                    .eq(CureConsult::getId, consultId)
                    .orderByDesc(CureConsult::getId);
            List<CureConsult> thisConsult = cureConsultService.list(wrapperThis);
            if (CollectionUtil.isNotEmpty(thisConsult)){
                return Boolean.TRUE;
            }
        }
        Wrapper<CureConsult> wrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, ucDoctorId)
                .eq(CureConsult::getPatientId, ucPatientId)
                .eq(CureConsult::getConsultType, ConsultTypeEnum.IMAGE_TEXT.getValue())
                .eq(CureConsult::getDeleteFlag,false)
                .eq(CureConsult::getCreatorType,BusinessConstant.ConsultCreatorType.PATIENT)
                .notIn(CureConsult::getConsultStatus,BusinessConstant.ConsultStatus.FINAL_NOT_STATUS)
                .ne(consultId!=null,CureConsult::getId, consultId)
                .orderByDesc(CureConsult::getId);
        List<CureConsult> consults = cureConsultService.list(wrapper);
        return CollectionUtil.isNotEmpty(consults) ? Boolean.TRUE : Boolean.FALSE;
    }
    @Override
    public Boolean checkFirstConsult(Long ucDoctorId, Long ucPatientId, Long consultId){
        // 判断是否为首诊
        if (checkConsult(ucDoctorId, ucPatientId, consultId)){
            return Boolean.FALSE;
        }
        // 判断医患绑定关系来源
        PatientPersonalDoctorDTO patientPersonalDoctorDTO;
        try {
            patientPersonalDoctorDTO = patientFacade.selectDoctorAndPatientRelation(ucPatientId,ucDoctorId);
        }catch (Exception e){
            log.error("获取医患绑定关系失败 ucPatientId:{} ucDoctorId:{}",ucPatientId,ucDoctorId);
            return Boolean.FALSE;
        }
        if (patientPersonalDoctorDTO == null){
            log.warn("没有医患绑定关系 ucPatientId:{} ucDoctorId:{}",ucPatientId,ucDoctorId);
            return Boolean.FALSE;
        }
        if (!firstCureFreeFromSource.contains(patientPersonalDoctorDTO.getSource())){
            log.info("获取医患绑定关系来源不是门诊 ucPatientId:{} ucDoctorId:{}",ucPatientId,ucDoctorId);
            return Boolean.FALSE;
        }
        // 判断是否设置首次诊断免费
        ConsultChargeGlobalVO consultChargeGlobalVO =  selectById( ucDoctorId,null);
        return consultChargeGlobalVO == null?Boolean.TRUE:Objects.equals(consultChargeGlobalVO.getFirsCureFree(),1);
    }

    @Override
    public Boolean checkDoctorAddCureFree(Long ucDoctorId){
        // 医生发起问诊默认免费
        ConsultChargeGlobalVO consultChargeGlobalVO =  selectById( ucDoctorId,null);
        return consultChargeGlobalVO == null?Boolean.TRUE:Objects.equals(consultChargeGlobalVO.getDoctorAddCureFree(),1);
    }

    @Override
    public Boolean selectConsultChargeBySource(Long ucDoctorId, Long doctorId, Integer source) {
        if (!firstCureFreeFromSource.contains(source)) {
            log.info("获取医患绑定关系来源不是门诊 ucDoctorId:{} doctorId:{} source:{}", ucDoctorId, doctorId, source);
            return Boolean.FALSE;
        }
        // 判断是否设置首次诊断免费
        ConsultChargeGlobalVO consultChargeGlobalVO = selectById(ucDoctorId, null);
        return consultChargeGlobalVO == null ? Boolean.TRUE : Objects.equals(consultChargeGlobalVO.getFirsCureFree(), 1);
    }
}
