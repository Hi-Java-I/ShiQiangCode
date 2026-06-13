package com.drstrong.health.user.service.doctorassistant.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.uaa.api.LoginFacade;
import com.drstrong.health.user.po.DaDoctorAssistantPO;
import com.drstrong.health.user.dao.DaDoctorAssistantDao;
import com.drstrong.health.user.dao.DaDoctorAssistantTypeDao;
import com.drstrong.health.user.entity.DaDoctorAssistantEntity;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.drstrong.health.user.service.doctorassistant.IDaDoctorAssistantService;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * <p>
 * 医生助手信息表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-28
 */
@Service
@Slf4j
public class DaDoctorAssistantServiceImpl extends ServiceImpl<DaDoctorAssistantDao, DaDoctorAssistantEntity> implements IDaDoctorAssistantService {
    @Resource
    private LoginFacade loginFacade;
    @Autowired
    private DaDoctorAssistantTypeDao daDoctorAssistantTypeDao;

    @Override
    public Integer updateAccountStatus(Long ucUserId, Integer accountStatus,Integer workOrderType) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("用户中心ID不能为空！");
        Ensure.that(accountStatus).isNotNull().orThrowBusinessException("账号状态不能为空！");

        Integer result = getBaseMapper().updateAccountStatus(ucUserId, accountStatus);
        DaDoctorAssistantEntity daDoctorAssistantEntity = getBaseMapper().selectByUcUserId(ucUserId);
        if (daDoctorAssistantEntity != null){
            //更新医助工单类型
            daDoctorAssistantTypeDao.updateByAssistantId(daDoctorAssistantEntity.getId(),workOrderType);
        }
        if (AccountStatusEnum.isDisable(accountStatus)) {
            // 如果是禁用则踢出
            loginFacade.logoutById(AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), ucUserId);
        }
        return result;
    }

    @Override
    public DaDoctorAssistantEntity selectByErpId(String erpId) {
        Ensure.that(erpId).isNotNullOrEmpty().orThrowBusinessException("erpId不能为空");
        return getBaseMapper().selectByErpId(erpId);
    }

    @Override
    public DaDoctorAssistantEntity selectByUcUserId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("ucUserId不能为空");
        return getBaseMapper().selectByUcUserId(ucUserId);
    }

    @Override
    public List<DaDoctorAssistantEntity> selectByUcUserIds(List<Long> ucUserIds) {
        Ensure.that(ucUserIds).isNotEmpty().orThrowBusinessException("ucUserIds不能为空");
        return getBaseMapper().selectByUcUserIds(ucUserIds);
    }

    @Override
    public DaDoctorAssistantVO selectDoctorAssistantByUcUserId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("ucUserId不能为空");
        return getBaseMapper().selectDoctorAssistantByUcUserId(ucUserId);
    }

    @Override
    public List<DaDoctorAssistantEntity> selectByUcType() {
        return getBaseMapper().selectByUcType();
    }

    @Override
    public Integer selectShiftStatusByUcUSerId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("ucUserId不能为空");
        return getBaseMapper().selectShiftStatusByUcUSerId(ucUserId);
    }

    @Override
    public Integer updateShiftStatus(Long ucUserId, Integer shiftStatus) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("ucUserId不能为空");
        Ensure.that(shiftStatus).isNotNull().orThrowBusinessException("shiftStatus不能为空");
        return getBaseMapper().updateShiftStatus(ucUserId, shiftStatus);
    }

    @Override
    public List<Long> selectUcUserIdByShiftStatus(Integer shiftStatus) {
        Ensure.that(shiftStatus).isNotNull().orThrowBusinessException("shiftStatus不能为空");
        return getBaseMapper().selectUcUserIdByShiftStatus(shiftStatus);
    }

    @Override
    public List<Long> selectUcUserIdByAccountStatus(Integer accountStatus) {
        Ensure.that(accountStatus).isNotNull().orThrowBusinessException("accountStatus不能为空");
        return getBaseMapper().selectUcUserIdByAccountStatus(accountStatus);
    }

    @Override
    public List<DaDoctorAssistantVO> selectAllUser(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("ucUserId不能为空");
        List<DaDoctorAssistantEntity> list = getBaseMapper().selectAllUser(ucUserId);
        List<DaDoctorAssistantVO> reList = new ArrayList<>();
        reList = entityBeanChangeToVoList(list, reList);
        return reList;
    }

    @Override
    public List<DaDoctorAssistantVO> selectByUcUserIdList(List<Long> ucUserIdList) {
        List<DaDoctorAssistantPO> list = getBaseMapper().selectByUcUserIdList(ucUserIdList);
        List<DaDoctorAssistantVO> reList = new ArrayList<>();
        reList = poChangeToVoList(list, reList);
        return reList;
    }

    @Override
    public List<Long> selectAllocatableAssistantIdList(Integer shiftStatus) {
        return getBaseMapper().selectAllocatableAssistantIdList(shiftStatus);
    }

    @Override
    public List<DaDoctorAssistantVO> selectAssistantIdByAccountStatus(Integer accountStatus) {
        List<DaDoctorAssistantPO> list = getBaseMapper().selectAssistantIdByAccountStatus(accountStatus);
        List<DaDoctorAssistantVO> reList = new ArrayList<>();
        reList = poChangeToVoList(list, reList);
        return reList;
    }

    @Override
    public List<DaDoctorAssistantVO> selectAssistantByUserIdList(List<Long> ucUserIdList) {
        List<DaDoctorAssistantEntity> list = getBaseMapper().selectAssistantByUserIdList(ucUserIdList);
        List<DaDoctorAssistantVO> reList = new ArrayList<>();
        reList = entityBeanChangeToVoList(list, reList);
        return reList;
    }

    @Override
    public DaDoctorAssistantVO selectByUcUserIdAndAccountStatus(Long ucUserId, Integer accountStatus) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("ucUserId不能为空");
        return BeanUtil.toBean(getBaseMapper().selectByUcUserIdAndAccountStatus(ucUserId, accountStatus), DaDoctorAssistantVO.class);
    }

    @Override
    public List<DaDoctorAssistantVO> selectAllUserByWorkOrderType(Long ucUserId, Integer workOrderType) {
        List<DaDoctorAssistantEntity> list = getBaseMapper().selectAllUserByWorkOrderType(ucUserId, workOrderType);
        List<DaDoctorAssistantVO> reList = new ArrayList<>();
        reList = entityBeanChangeToVoList(list, reList);
        return reList;
    }

    @Override
    public DaDoctorAssistantVO selectByUcUserIdAndNotDel(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("ucUserId不能为空");
        return BeanUtil.toBean(getBaseMapper().selectByUcUserIdAndNotDel(ucUserId), DaDoctorAssistantVO.class);
    }

    @Override
    public List<DaDoctorAssistantVO> selectByErpIdList(List<String> erpIdList) {
        Ensure.that(erpIdList).isNotEmpty().orThrowBusinessException("erpId不能为空");
        List<DaDoctorAssistantEntity> list = getBaseMapper().selectByErpIdList(erpIdList);
        List<DaDoctorAssistantVO> reList = new ArrayList<>();
        reList = entityBeanChangeToVoList(list, reList);
        return reList;
    }

    private List<DaDoctorAssistantVO> entityBeanChangeToVoList(List<DaDoctorAssistantEntity> list, List<DaDoctorAssistantVO> reList) {
        if (!list.isEmpty()) {
            reList = list.stream().map(l -> {
                DaDoctorAssistantVO vo = new DaDoctorAssistantVO();
                BeanUtils.copyProperties(l, vo);
                return vo;
            }).collect(Collectors.toList());
        }
        return reList;
    }

    private List<DaDoctorAssistantVO> poChangeToVoList(List<DaDoctorAssistantPO> list, List<DaDoctorAssistantVO> reList) {
        if (!list.isEmpty()) {
            reList = list.stream().map(l -> {
                DaDoctorAssistantVO vo = new DaDoctorAssistantVO();
                BeanUtils.copyProperties(l, vo);
                return vo;
            }).collect(Collectors.toList());
        }
        return reList;
    }

    @Override
    public List<DaDoctorAssistantVO> selectAllNotDel() {
        List<DaDoctorAssistantEntity> daDoctorAssistantEntityList  =  this.list(new LambdaQueryWrapper<DaDoctorAssistantEntity>().eq(DaDoctorAssistantEntity::getDelFlag,0));
        return  BeanUtil.copyToList(daDoctorAssistantEntityList, DaDoctorAssistantVO.class);
    }

    @Override
    public List<DaDoctorAssistantVO> selectByShiftStatusAndType(Integer shiftStatus, Integer type) {
        Ensure.that(shiftStatus).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(type).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        List<DaDoctorAssistantEntity> list = getBaseMapper().selectByShiftStatusAndType(shiftStatus, type);
        return buildDaDoctorAssistantVoListByEntityList(list);
    }

    @Override
    public List<DaDoctorAssistantVO> selectByShiftStatus(Integer shiftStatus) {
        Ensure.that(shiftStatus).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        List<DaDoctorAssistantPO> list = getBaseMapper().selectByShiftStatus(shiftStatus);
        List<DaDoctorAssistantVO> reList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            for(DaDoctorAssistantPO po : list) {
                DaDoctorAssistantVO vo = new DaDoctorAssistantVO();
                BeanUtils.copyProperties(po, vo);
                reList.add(vo);
            }
        }
        return reList;
    }

    @Override
    public List<DaDoctorAssistantVO> selectByDepIds(List<Long> depIds) {
        if (CollUtil.isEmpty(depIds)) {
            return new ArrayList<>();
        }
        List<DaDoctorAssistantPO> list = getBaseMapper().selectByDepIds(depIds);
        List<DaDoctorAssistantVO> reList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            for(DaDoctorAssistantPO po : list) {
                DaDoctorAssistantVO vo = new DaDoctorAssistantVO();
                BeanUtils.copyProperties(po, vo);
                reList.add(vo);
            }
        }
        return reList;
    }

    private List<DaDoctorAssistantVO> buildDaDoctorAssistantVoListByEntityList(List<DaDoctorAssistantEntity> list) {
        List<DaDoctorAssistantVO> reList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            for(DaDoctorAssistantEntity entity : list) {
                DaDoctorAssistantVO vo = new DaDoctorAssistantVO();
                BeanUtils.copyProperties(entity, vo);
                reList.add(vo);
            }
        }
        return reList;
    }

}
