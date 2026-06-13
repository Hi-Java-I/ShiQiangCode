package com.drstrong.health.user.service.doctorhelper.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.api.LoginFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.constants.DoctorHelperConstant;
import com.drstrong.health.user.dao.DhDoctorHelperMapper;
import com.drstrong.health.user.dto.HelperBindDoctorDTO;
import com.drstrong.health.user.dto.HelperBindInfoDTO;
import com.drstrong.health.user.entity.DhDoctorHelperEntity;
import com.drstrong.health.user.entity.UcUserBindRecordEntity;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.drstrong.health.user.enums.ServerErrorCodeEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.service.doctorhelper.IDhDoctorHelperService;
import com.drstrong.health.user.service.ucenter.IUcUserBindRecordService;
import com.drstrong.health.user.utils.DoctorHelperUtil;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * <p>
 * 医生辅助账号信息表 服务实现类
 * </p>
 *
 * @author zzw
 * @since 2023-07-26
 */
@Service
@Slf4j
public class DhDoctorHelperServiceImpl extends ServiceImpl<DhDoctorHelperMapper, DhDoctorHelperEntity> implements IDhDoctorHelperService {

    @Autowired
    private DhDoctorHelperMapper dhDoctorHelperMapper;

    @Autowired
    private IUcUserBindRecordService bindRecordService;

    @Autowired
    private LoginFacade loginFacade;

    @Resource
    private DoctorFacade doctorFacade;

    @Autowired
    private UcUserFacade ucUserFacade;

    /**
     * 辅助账号登录验证
     *
     * @param userName
     * @param password
     * @return
     */
    @Override
    public DoctorHelperInfoVO loginVerify(String userName, String password) {
        if (StringUtils.isEmpty(userName) || StringUtils.isEmpty(password)) {
            return null;
        }
        LambdaQueryWrapper<DhDoctorHelperEntity> queryWrapper = new LambdaQueryWrapper<DhDoctorHelperEntity>()
                .eq(DhDoctorHelperEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(DhDoctorHelperEntity::getPhone, userName);
        DhDoctorHelperEntity dhDoctorHelperEntity = dhDoctorHelperMapper.selectOne(queryWrapper);
        if (ObjectUtil.isNull(dhDoctorHelperEntity)) {
            return null;
        }
        String truePassword = DoctorHelperUtil.getDecryptData(dhDoctorHelperEntity.getPhone(), dhDoctorHelperEntity.getPassword());
        if (!Objects.equals(truePassword, password)) {
            return null;
        }
        DoctorHelperInfoVO doctorHelperInfoVO = new DoctorHelperInfoVO();
        BeanUtils.copyProperties(dhDoctorHelperEntity, doctorHelperInfoVO);
        return doctorHelperInfoVO;
    }

    @Override
    public List<DoctorHelperInfoVO> queryByPhones(List<String> phones) {
        List<DoctorHelperInfoVO> result = Collections.emptyList();
        LambdaQueryWrapper<DhDoctorHelperEntity> queryWrapper = new LambdaQueryWrapper<DhDoctorHelperEntity>()
                .eq(DhDoctorHelperEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .in(DhDoctorHelperEntity::getPhone, phones);
        List<DhDoctorHelperEntity> list = this.list(queryWrapper);
        if (ArrayUtil.isNotEmpty(list)) {
            result = BeanUtil.copyToList(list, DoctorHelperInfoVO.class);
        }
        return result;
    }

    @Override
    public List<HelperBindInfoDTO> queryIfBindDoctorByPhones(List<String> phones) {
        List<HelperBindInfoDTO> bindInfoDTOS = getBaseMapper().queryIfBindDoctorByPhones(phones);
        return ArrayUtil.isEmpty(bindInfoDTOS) ? Collections.emptyList() : bindInfoDTOS;
    }

    @Override
    public Result<Boolean> batchBindDoctor(List<HelperBindDoctorDTO> bindDoctorList) {
        log.info("辅助账号医生绑定关系param:{}", bindDoctorList);
        if (ArrayUtil.isEmpty(bindDoctorList)) {
            return Result.failed(ResultStatus.PARAM_ERROR);
        }
        List<UcUserBindRecordEntity> bindRecordList = new ArrayList<>();
        for (HelperBindDoctorDTO dto : bindDoctorList) {
            Long helperUcId = dto.getHelperUcId();
            Long doctorUcId = dto.getDoctorUcId();
            if (ObjectUtil.hasEmpty(helperUcId, doctorUcId)) {
                return Result.failed(ResultStatus.PARAM_ERROR);
            }
            Result<DoctorVO> doctorVOResult = doctorFacade.selectByUcUserId(doctorUcId);
            if(!doctorVOResult.isSuccess() || ObjectUtil.isNull(doctorVOResult.getData())){
                return Result.failed(ServerErrorCodeEnum.USER_NOT_EXIST);
            }
            DoctorHelperInfoVO helperInfoVO = queryByUcUserId(helperUcId);
            if(ObjectUtil.isNull(helperInfoVO)){
                return Result.failed(ServerErrorCodeEnum.USER_NOT_EXIST);
            }
            UcUserBindRecordEntity bindRecord = getHelperBindDoctorRecord(helperUcId, doctorUcId);
            if (ObjectUtil.isNull(bindRecord)) {
                bindRecord = new UcUserBindRecordEntity();
                bindRecord.setBindUser(helperUcId);
                bindRecord.setBeBindUser(doctorUcId);
                bindRecord.setBindType(DoctorHelperConstant.HELPER_BIND_DOCTOR_RELATION);
                bindRecord.setRelationType(DoctorHelperConstant.HELPER_BIND_DOCTOR_RELATION);
                bindRecord.setSource(UcUserSourceEnum.HELPER_BIND_DOCTOR_CMS.getValue());
            } else {
                if (ObjectUtil.notEqual(bindRecord.getDelFlag(), DelFlagEnum.NO.getValue())) {
                    bindRecord.setDelFlag(DelFlagEnum.NO.getValue());
                } else {
                    return Result.failed(String.format("%d已绑定医生%d", helperUcId, doctorUcId));
                }
            }
            bindRecordList.add(bindRecord);
        }
        boolean result = bindRecordService.saveOrUpdateBatch(bindRecordList);
        log.info("批量保存辅助账号医生绑定关系:{}", result);
        return Result.success(result);
    }

    @Override
    public UcUserBindRecordEntity getHelperBindDoctorRecord(Long helperUcId, Long doctorUcId) {
        LambdaQueryWrapper<UcUserBindRecordEntity> queryWrapper = new LambdaQueryWrapper<UcUserBindRecordEntity>()
                .eq(UcUserBindRecordEntity::getBindUser, helperUcId)
                .eq(UcUserBindRecordEntity::getBeBindUser, doctorUcId)
                .eq(UcUserBindRecordEntity::getBindType, DoctorHelperConstant.HELPER_BIND_DOCTOR_RELATION)
                .eq(UcUserBindRecordEntity::getRelationType, DoctorHelperConstant.HELPER_BIND_DOCTOR_RELATION)
                .eq(UcUserBindRecordEntity::getSource, UcUserSourceEnum.HELPER_BIND_DOCTOR_CMS.getValue());
        return bindRecordService.getOne(queryWrapper);
    }

    @Override
    public DoctorHelperInfoVO queryByUcUserId(Long ucUserId) {
        LambdaQueryWrapper<DhDoctorHelperEntity> queryWrapper = new LambdaQueryWrapper<DhDoctorHelperEntity>()
                .eq(DhDoctorHelperEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(DhDoctorHelperEntity::getUcUserId, ucUserId);
        return Optional.ofNullable(dhDoctorHelperMapper.selectOne(queryWrapper))
                .map(dhDoctorHelperEntity -> BeanUtil.copyProperties(dhDoctorHelperEntity, DoctorHelperInfoVO.class))
                .orElse(null);
    }

    @Override
    public DoctorHelperInfoVO queryById(Long id) {
        LambdaQueryWrapper<DhDoctorHelperEntity> queryWrapper = new LambdaQueryWrapper<DhDoctorHelperEntity>()
                .eq(DhDoctorHelperEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(DhDoctorHelperEntity::getId, id);
        return Optional.ofNullable(dhDoctorHelperMapper.selectOne(queryWrapper))
                .map(dhDoctorHelperEntity -> BeanUtil.copyProperties(dhDoctorHelperEntity, DoctorHelperInfoVO.class))
                .orElse(null);
    }

    @Override
    public List<DoctorHelperInfoVO> queryByUcUserIdList(List<Long> ucUserIdList) {
        LambdaQueryWrapper<DhDoctorHelperEntity> queryWrapper = new LambdaQueryWrapper<DhDoctorHelperEntity>()
                .eq(DhDoctorHelperEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .in(DhDoctorHelperEntity::getUcUserId, ucUserIdList);
        List<DhDoctorHelperEntity> dhDoctorHelperEntities = dhDoctorHelperMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(dhDoctorHelperEntities)) {
            return Lists.newArrayList();
        }
        List<DoctorHelperInfoVO> doctorHelperInfoVOList = Lists.newArrayListWithCapacity(dhDoctorHelperEntities.size());
        for (DhDoctorHelperEntity dhDoctorHelperEntity : dhDoctorHelperEntities) {
            doctorHelperInfoVOList.add(BeanUtil.copyProperties(dhDoctorHelperEntity, DoctorHelperInfoVO.class));
        }
        return doctorHelperInfoVOList;
    }

    @Override
    public void updateAccountStatusByPhone(String phone, Integer accountStatus) {
        if (ObjectUtil.hasEmpty(phone, accountStatus)) {
            throw new BusinessException("参数不能为空！");
        }
        if (accountStatus > 1 || accountStatus < 0) {
            throw new BusinessException("非法参数！");
        }
        LambdaQueryWrapper<DhDoctorHelperEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DhDoctorHelperEntity::getPhone, phone).eq(DhDoctorHelperEntity::getDelFlag, DelFlagEnum.NO.getValue());
        DhDoctorHelperEntity doctorHelperEntity = getOne(wrapper);
        if (ObjectUtil.isNull(doctorHelperEntity)) {
            throw new BusinessException("辅助账号不存在！");
        }
        doctorHelperEntity.setAccountStatus(accountStatus);
        this.updateById(doctorHelperEntity);
        if (AccountStatusEnum.isDisable(accountStatus)) {
            // 如果是禁用则踢出
            loginFacade.logoutById(AccountTypeEnum.DOCTOR_HELPER.getValue(), doctorHelperEntity.getUcUserId());
        }
    }

    @Override
    public List<DoctorHelperInfoVO> queryHelperInfoByUcDoctorId(Long ucDoctorId) {
        return this.getBaseMapper().queryHelperInfoByUcDoctorId(ucDoctorId);
    }
}
