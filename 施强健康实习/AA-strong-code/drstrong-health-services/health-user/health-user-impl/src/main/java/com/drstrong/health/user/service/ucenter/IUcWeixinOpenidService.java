package com.drstrong.health.user.service.ucenter;

import com.drstrong.health.user.dto.UcWeixinOpenidDTO;
import com.drstrong.health.user.entity.UcWeixinOpenidEntity;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 用户微信openId 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-03
 */
public interface IUcWeixinOpenidService extends IService<UcWeixinOpenidEntity> {
    String selectOpenId(Long userId, Integer accountType, Integer platformType);

    String selectUserName(String openId);

    Long selectUserId(String openId);

    /**
     * 清空微信openId数据
     */
    void realDelAll();

    /**
     * 通过user_id、open_id、union_id、account_type、platform_type查询是否存在记录
     */
    boolean checkWeixinOpenidExist(Long userId, String unionid, String openid, Integer accountType, Integer platformType);


    void saveOrUpdate(UcWeixinOpenidDTO ucWeixinOpenidDTO);
}
