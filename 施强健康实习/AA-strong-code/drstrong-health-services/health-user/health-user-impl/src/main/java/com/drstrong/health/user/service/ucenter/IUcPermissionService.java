package com.drstrong.health.user.service.ucenter;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.UcPermissionEntity;
import com.drstrong.health.user.vo.UcPermissionVO;

import java.util.List;

/**
 * 权限 服务类
 * @author gujiadi@cnstrong.cn
 * @date 2021/11/2
 */
public interface IUcPermissionService extends IService<UcPermissionEntity> {

    List<UcPermissionVO> getPermission();
}


