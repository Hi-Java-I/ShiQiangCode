package com.drstrong.health.user.service.ucenter.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.DesensitizedUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.PlatformTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.user.config.wx.WeChatConfig;
import com.drstrong.health.user.constants.PatientConstant;
import com.drstrong.health.user.dao.UcWeixinOpenidDao;
import com.drstrong.health.user.dto.UcWeixinOpenidDTO;
import com.drstrong.health.user.entity.UcWeixinOpenidEntity;
import com.drstrong.health.user.service.ucenter.IUcPatientAccountTypeInfoService;
import com.drstrong.health.user.service.ucenter.IUcWeixinOpenidService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;

/**
 * <p>
 * 用户微信openId 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-03
 */
@Service
public class UcWeixinOpenidServiceImpl extends ServiceImpl<UcWeixinOpenidDao, UcWeixinOpenidEntity> implements IUcWeixinOpenidService {

    @Resource
    private WeChatConfig weChatConfig;

    @Autowired
    private IUcPatientAccountTypeInfoService ucPatientAccountTypeInfoService;

    @Override
    public String selectOpenId(Long userId, Integer accountType, Integer platformType) {
        if (null == userId || null == accountType || null == platformType) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        return getBaseMapper().selectOpenId(userId, accountType, platformType);
    }

    @Override
    public String selectUserName(String openId) {
        String realName = getBaseMapper().selectUserRealName(openId);
        if (StringUtils.isEmpty(realName)){
            String nickName = getBaseMapper().selectUserNickName(openId);
            if (StringUtils.isEmpty(nickName)){
                //手机号码脱敏
                String mobile = getBaseMapper().selectMobile(openId);
                return DesensitizedUtil.mobilePhone(mobile);
            }
            return nickName;
        }
        return realName;
    }

    @Override
    public Long selectUserId(String openId) {
        return getBaseMapper().selectUserId(openId);
    }

    @Override
    public void realDelAll() {
        baseMapper.deleteWeixinOpenid();
    }

    @Override
    public boolean checkWeixinOpenidExist(Long userId, String unionid, String openid, Integer accountType, Integer platformType) {
        QueryWrapper<UcWeixinOpenidEntity> wrapper = Wrappers.query();
        wrapper.lambda().eq(UcWeixinOpenidEntity::getUserId, userId)
                .eq(UcWeixinOpenidEntity::getUnionId, unionid)
                .eq(UcWeixinOpenidEntity::getOpenId, openid)
                .eq(UcWeixinOpenidEntity::getAccountType, accountType)
                .eq(UcWeixinOpenidEntity::getPlatformType, platformType);
        int count = this.count(wrapper);
        return count > 0;
    }

    @Override
    public void saveOrUpdate(UcWeixinOpenidDTO ucWeixinOpenidDTO) {
        Ensure.that(ucWeixinOpenidDTO).isNotNull().orThrowParameterException("ucWeixinOpenidDTO参数为null！");
        Ensure.that(ucWeixinOpenidDTO.getUserId()).isNotNull().orThrowParameterException("userId参数不能为null！");
        Ensure.that(ucWeixinOpenidDTO.getAccountType()).isNotNull().orThrowParameterException("accountType参数不能为null！");
        Ensure.that(ucWeixinOpenidDTO.getPlatformType()).isNotNull().orThrowParameterException("platformType参数不能为null！");


        UcWeixinOpenidEntity ucWeixinOpenid = BeanUtil.toBean(ucWeixinOpenidDTO, UcWeixinOpenidEntity.class);
        ucWeixinOpenid.init();
        if (PlatformTypeEnum.isWeChatApplet(ucWeixinOpenidDTO.getPlatformType())) {
            ucWeixinOpenid.setAppId(weChatConfig.miniappProperties().getAppId());
        }

        LambdaUpdateWrapper<UcWeixinOpenidEntity> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UcWeixinOpenidEntity::getUserId, ucWeixinOpenid.getUserId());
        updateWrapper.eq(UcWeixinOpenidEntity::getAccountType, ucWeixinOpenid.getAccountType());
        updateWrapper.eq(UcWeixinOpenidEntity::getPlatformType, ucWeixinOpenid.getPlatformType());

        this.saveOrUpdate(ucWeixinOpenid, updateWrapper);

        // 保存数据库  saveOrUpdate保证了三个字段的联合唯一性, 即使执行多次也不会造成数据异常
        ucPatientAccountTypeInfoService.saveUcPatientAccountTypeInfo(ucWeixinOpenidDTO.getUnionId(),
                ucWeixinOpenidDTO.getUserId(), PatientConstant.PATIENT_ACCOUNT_TYPE_WECHAT);
    }
}
