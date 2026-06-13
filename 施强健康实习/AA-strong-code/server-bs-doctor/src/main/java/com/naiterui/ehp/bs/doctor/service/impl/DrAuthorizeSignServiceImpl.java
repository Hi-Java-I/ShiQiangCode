package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.naiterui.ehp.bp.domain.DrAuthorizeSign;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.constants.DoctorConstants;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.mapper.DrAuthorizeSignMapper;
import com.naiterui.ehp.bs.doctor.service.DrAuthorizeSignService;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.utils.RedisUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
* 医生签名授权表
*
* @author zzw
* @date 2021-12-08 14:47:17
*/
@Service
public class DrAuthorizeSignServiceImpl extends ServiceImpl<DrAuthorizeSignMapper, DrAuthorizeSign> implements DrAuthorizeSignService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrAuthorizeSignServiceImpl.class);

    @Autowired
    private DrAuthorizeSignMapper drAuthorizeSignMapper;
    @Autowired
    private UcUserFacade ucUserFacade;

    @Override
    public boolean closeAuthorizeSign(Long doctorId) throws BusinessException {
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).build()).getData();
        if (data == null || data.getUcDoctorId() == null){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "获取用户中心id失败");
        }
        QueryWrapper<DrAuthorizeSign> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(DrAuthorizeSign::getDoctorId,doctorId);
        DrAuthorizeSign drAuthorizeSign = drAuthorizeSignMapper.selectOne(queryWrapper);
        if(null == drAuthorizeSign || drAuthorizeSign.getAuthorizeSignStatus().equals(DoctorConstants.NO_AUTHORIZATION_SIGN)){
            throw new BusinessException(ExceptionCodes.UPDAET_DOCTOR_RELATION_RESET);
        }
        drAuthorizeSign.setChangedAt(new Date());
        drAuthorizeSign.setAuthorizeSignStatus(DoctorConstants.NO_AUTHORIZATION_SIGN);
        //签名授权缓存
        RedisUtils.set(PropertyValueConstants.DR_AUTHORIZATION_SIGN_STATUS + data.getUcDoctorId(),DoctorConstants.NO_AUTHORIZATION_SIGN,PropertyValueConstants.DR_AUTHORIZATION_SIGN_STATUS_CACHE_DATE);
        return drAuthorizeSignMapper.updateById(drAuthorizeSign) > 0 ;
    }

    @Override
    @Transactional
    public boolean openAuthorizeSign(Long doctorId) throws BusinessException {
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).build()).getData();
        if (data == null || data.getUcDoctorId() == null){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "获取用户中心id失败");
        }
        QueryWrapper<DrAuthorizeSign> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(DrAuthorizeSign::getUcDoctorId, data.getUcDoctorId());
        DrAuthorizeSign sign = drAuthorizeSignMapper.selectOne(queryWrapper);
        Date now = new Date();
        if(null != sign && sign.getAuthorizeSignStatus().equals(DoctorConstants.YES_AUTHORIZATION_SIGN)){
            throw new BusinessException(ExceptionCodes.UPDAET_DOCTOR_RELATION_RESET);
        }
        int result = 0;
        if(sign == null){
            DrAuthorizeSign drAuthorizeSign = new DrAuthorizeSign();
            drAuthorizeSign.setDoctorId(doctorId)
                    .setUcDoctorId(data.getUcDoctorId())
                    .setAuthorizeSignStatus(DoctorConstants.YES_AUTHORIZATION_SIGN)
                    .setCreatedAt(now)
                    .setChangedAt(now)
                    .setIsRemind(DoctorConstants.YES_AUTHORIZATION_SIGN_REMIND);
            result = drAuthorizeSignMapper.insert(drAuthorizeSign);
        } else {
            if(sign.getAuthorizeSignStatus().equals(DoctorConstants.NO_AUTHORIZATION_SIGN)){
                sign.setChangedAt(now).setAuthorizeSignStatus(DoctorConstants.YES_AUTHORIZATION_SIGN);
                result = drAuthorizeSignMapper.updateById(sign);
            }
        }
        //签名授权缓存
        RedisUtils.set(PropertyValueConstants.DR_AUTHORIZATION_SIGN_STATUS + data.getUcDoctorId(), DoctorConstants.YES_AUTHORIZATION_SIGN, PropertyValueConstants.DR_AUTHORIZATION_SIGN_STATUS_CACHE_DATE);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean ifRemind(Long doctorId) throws BusinessException {
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).build()).getData();
        if (data == null || data.getUcDoctorId() == null){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "获取用户中心id失败");
        }
        QueryWrapper<DrAuthorizeSign> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(DrAuthorizeSign::getUcDoctorId, data.getUcDoctorId());
        DrAuthorizeSign drAuthorizeSign = drAuthorizeSignMapper.selectOne(queryWrapper);
        Date now = new Date();
        boolean ifRemind = true;
        if(null == drAuthorizeSign){
            ifRemind = false;
            DrAuthorizeSign ds = new DrAuthorizeSign();
            ds.setChangedAt(now)
                    .setCreatedAt(now)
                    .setChangedAt(now)
                    .setUcDoctorId(data.getUcDoctorId())
                    .setDoctorId(doctorId)
                    .setAuthorizeSignStatus(DoctorConstants.NO_AUTHORIZATION_SIGN)
                    .setIsRemind(DoctorConstants.YES_AUTHORIZATION_SIGN_REMIND);
            drAuthorizeSignMapper.insert(ds);
        } else {
            if (drAuthorizeSign.getAuthorizeSignStatus().equals(DoctorConstants.NO_AUTHORIZATION_SIGN) && DateUtil.between(drAuthorizeSign.getChangedAt(), now, DateUnit.DAY) >= 7){
                ifRemind = false;
                drAuthorizeSign.setChangedAt(now).setIsRemind(DoctorConstants.YES_AUTHORIZATION_SIGN_REMIND);
                drAuthorizeSignMapper.updateById(drAuthorizeSign);
            }
        }
        return ifRemind;
    }

    @Override
    @Transactional(readOnly = false)
    public Integer getAuthorizeSign(Long doctorId) throws BusinessException {
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).build()).getData();
        if (data == null || data.getUcDoctorId() == null){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "获取用户中心id失败");
        }
        Integer authorizeSignStatus = (Integer) RedisUtils.get(PropertyValueConstants.DR_AUTHORIZATION_SIGN_STATUS + data.getUcDoctorId());
        if(null == authorizeSignStatus){
            QueryWrapper<DrAuthorizeSign> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(DrAuthorizeSign::getDoctorId,doctorId);
            DrAuthorizeSign drAuthorizeSign = drAuthorizeSignMapper.selectOne(queryWrapper);
            if(null != drAuthorizeSign){
                authorizeSignStatus = drAuthorizeSign.getAuthorizeSignStatus();
            } else {
                authorizeSignStatus = DoctorConstants.NO_AUTHORIZATION_SIGN_REMIND;
            }
            RedisUtils.set(PropertyValueConstants.DR_AUTHORIZATION_SIGN_STATUS + data.getUcDoctorId(), authorizeSignStatus, PropertyValueConstants.DR_AUTHORIZATION_SIGN_STATUS_CACHE_DATE);
        }
        return authorizeSignStatus;
    }
}