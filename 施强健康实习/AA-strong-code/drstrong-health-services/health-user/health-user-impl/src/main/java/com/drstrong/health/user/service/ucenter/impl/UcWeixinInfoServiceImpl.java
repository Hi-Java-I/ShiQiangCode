package com.drstrong.health.user.service.ucenter.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.entity.UcWeixinInfoEntity;
import com.drstrong.health.user.dao.UcWeixinInfoDao;
import com.drstrong.health.user.enums.ServerErrorCodeEnum;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import com.drstrong.health.user.service.ucenter.IUcWeixinInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <p>
 * 用户微信信息 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-03
 */
@Service
public class UcWeixinInfoServiceImpl extends ServiceImpl<UcWeixinInfoDao, UcWeixinInfoEntity> implements IUcWeixinInfoService {

    @Resource
    private IUcUserService ucUserService;

    @Override
    public void realDelAll() {
        baseMapper.deleteWeixinInfo();
    }

    @Override
    public UcWeixinInfoEntity getWeixinInfoByUserIdAndUnionId(Long userId, String unionid) {
        QueryWrapper<UcWeixinInfoEntity> wrapper = Wrappers.query();
        wrapper.lambda().eq(UcWeixinInfoEntity::getUserId, userId)
                .eq(UcWeixinInfoEntity::getUnionId, unionid);
        return getOne(wrapper);
    }

    @Override
    public Integer updateBindWeChatNoticeFlag(Long ucUserId, Integer noticeFlag) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("ucUserId不能为空！");
        Ensure.that(noticeFlag).isNotNull().orThrowBusinessException("noticeFlag不能为空！");
        return getBaseMapper().updateBindWeChatNoticeFlag(ucUserId, noticeFlag);
    }

    @Override
    public Boolean getBindWeChatNoticeFlag(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException("ucUserId不能为空！");
        UcWeixinInfoEntity ucWeixinInfoEntity = getBaseMapper().selectByUcUserId(ucUserId);

        // 兼容一些微信info未初始化的数据
        if (null == ucWeixinInfoEntity) {
            UcUserEntity ucUser = ucUserService.getById(ucUserId);
            Ensure.that(ucUser).isNotNull().orThrowBusinessException(ServerErrorCodeEnum.USER_NOT_EXIST);
            if (CharSequenceUtil.isNotBlank(ucUser.getUnionId())) {
                UcWeixinInfoEntity data = UcWeixinInfoEntity.initDefault(ucUserId, ucUser.getUnionId());
                data.setNoticeBindFlag(YesNoEnum.NO.getValue());
                save(data);
            }
            return true;
        }

        // 如果已经绑定微信
        if (YesNoEnum.isYes(ucWeixinInfoEntity.getSubscribe())) {
            // 且提示标记还是为ture
            if (YesNoEnum.isYes(ucWeixinInfoEntity.getNoticeBindFlag())) {
                // 更新提示标记
                updateBindWeChatNoticeFlag(ucUserId, YesNoEnum.NO.getValue());
            }
            return false;
        } else {
            // 如果未绑定微信,查询数据库提示的标记
            return YesNoEnum.isYes(ucWeixinInfoEntity.getNoticeBindFlag());
        }
    }

}
