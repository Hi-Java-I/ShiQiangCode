package com.drstrong.health.uaa.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.uaa.domain.UcRole;
import com.drstrong.health.uaa.mapper.UcRoleMapper;
import com.drstrong.health.uaa.service.IUcRoleService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 角色 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-08-30
 */
@Service
public class UcRoleServiceImpl extends ServiceImpl<UcRoleMapper, UcRole> implements IUcRoleService {
}
