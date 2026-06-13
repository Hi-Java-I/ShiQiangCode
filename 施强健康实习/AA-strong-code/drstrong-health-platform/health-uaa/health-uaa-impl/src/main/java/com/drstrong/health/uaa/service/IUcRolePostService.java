package com.drstrong.health.uaa.service;

import com.drstrong.health.uaa.domain.UcRolePost;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 岗位与角色对应关系 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-02
 */
public interface IUcRolePostService extends IService<UcRolePost> {
    Long selectRoleIdByPostId(Long postId);
}
