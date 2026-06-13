package com.drstrong.health.datasync.service.cms.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.datasync.dao.mybatis.cms.CmsUserEntityMapper;
import com.drstrong.health.datasync.model.cms.entity.CmsUserEntity;
import com.drstrong.health.datasync.service.cms.CmsUserService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * CMS 用户类
 *
 * @author liuqiuyi
 * @date 2024/3/13 10:01
 */
@Slf4j
@Service
public class CmsUserServiceImpl extends ServiceImpl<CmsUserEntityMapper, CmsUserEntity> implements CmsUserService {
    /**
     * 老的系统操作用户集合
     */
    @Value("#{'${old.user.str.list}'.split(',')}")
    private Set<String> oldUserStrList;

    /**
     * 缓存cms用户名和id
     */
    private static final Map<String, Long> CMS_USER_NAME_AND_ID_MAP = Maps.newHashMapWithExpectedSize(20);

    /**
     * 根据cms用户名或者id
     *
     * @param cmsName
     * @author liuqiuyi
     * @date 2024/3/13 10:08
     */
    @Override
    public Long getUserIdByCmsName(String cmsName) {
        if (StrUtil.isBlank(cmsName)) {
            return 0L;
        }
        // 1.先从缓存中获取
        if (CMS_USER_NAME_AND_ID_MAP.containsKey(cmsName)) {
            return CMS_USER_NAME_AND_ID_MAP.get(cmsName);
        }
        // 2.从数据中获取，放入缓存
        List<CmsUserEntity> cmsUserEntityList = lambdaQuery().eq(CmsUserEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(CmsUserEntity::getUsername, cmsName)
                .or()
                .eq(CmsUserEntity::getName, cmsName)
                .list();
        if (CollectionUtil.isEmpty(cmsUserEntityList)) {
            return 0L;
        }
        Long userId = cmsUserEntityList.get(0).getId();
        return CMS_USER_NAME_AND_ID_MAP.put(cmsName, userId);
    }


    /**
     * 转换用户 id
     * <p> 原有订单日志表中,都是使用的用户名称,里面即包含了真实用户名称,也有一些系统名称 </p>
     *
     * @author liuqiuyi
     * @date 2022/11/11 16:17
     */
    @Override
    public Long converUserId(String userName, Long ucUserId) {
        if (StrUtil.isBlank(userName)) {
            return 0L;
        }
        return oldUserStrList.contains(userName) ? 0L : ucUserId;
    }
}
