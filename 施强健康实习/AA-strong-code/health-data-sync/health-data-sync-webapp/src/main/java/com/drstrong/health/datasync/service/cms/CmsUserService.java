package com.drstrong.health.datasync.service.cms;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.cms.entity.CmsUserEntity;

/**
 * @author mybatis plus generator
 * @since 2022-11-10
 */
public interface CmsUserService extends IService<CmsUserEntity> {

    /**
     * 根据cms用户名或者id
     *
     * @author liuqiuyi
     * @date 2024/3/13 10:08
     */
    Long getUserIdByCmsName(String cmsName);

    /**
     * 转换用户 id
     * <p> 原有订单日志表中,都是使用的用户名称,里面即包含了真实用户名称,也有一些系统名称 </p>
     *
     * @author liuqiuyi
     * @date 2022/11/11 16:17
     */
    Long converUserId(String userName, Long ucUserId);
}
