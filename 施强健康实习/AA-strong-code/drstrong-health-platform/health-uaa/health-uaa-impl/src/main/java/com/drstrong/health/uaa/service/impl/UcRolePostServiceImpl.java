package com.drstrong.health.uaa.service.impl;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.uaa.domain.UcRolePost;
import com.drstrong.health.uaa.mapper.UcRolePostMapper;
import com.drstrong.health.uaa.service.IUcRolePostService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 岗位与角色对应关系 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-02
 */
@Service
public class UcRolePostServiceImpl extends ServiceImpl<UcRolePostMapper, UcRolePost> implements IUcRolePostService {

    @Override
    public Long selectRoleIdByPostId(Long postId) {
        Ensure.that(postId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().selectRoleIdByPostId(postId);
    }
}
