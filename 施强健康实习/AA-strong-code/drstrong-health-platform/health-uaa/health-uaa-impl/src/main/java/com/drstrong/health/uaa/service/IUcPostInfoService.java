package com.drstrong.health.uaa.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.uaa.domain.UcPostInfo;

import java.util.List;

/**
 * <p>
 * 岗位表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-02
 */
public interface IUcPostInfoService extends IService<UcPostInfo> {
    /**
     * 登录时生成岗位与角色
     * @param ucPostInfo
     * @return
     */
    void generatePostInfoAndBindRole(Long ucUserId, UcPostInfo ucPostInfo);

    /**
     * 获取销售端权限
     * @return
     */
    List<String> initAssistantPermission();
}
