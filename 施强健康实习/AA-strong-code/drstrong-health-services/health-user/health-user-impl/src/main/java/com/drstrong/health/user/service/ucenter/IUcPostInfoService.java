package com.drstrong.health.user.service.ucenter;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.user.dto.request.PermissionParam;
import com.drstrong.health.user.entity.UcPostInfoEntity;
import com.drstrong.health.user.vo.UcPostInfoVO;

/**
 * 岗位 服务类
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/11/1
 */
public interface IUcPostInfoService extends IService<UcPostInfoEntity> {

    PageResult<UcPostInfoVO> getPostList(Integer pageNo, Integer pageSize);

    void savePermission(PermissionParam permissionParam);
}


