package com.drstrong.health.user.service.signinfo;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.dto.request.UcUserSignInfoRequest;
import com.drstrong.health.user.dto.response.UcUserSignInfoResponse;
import com.drstrong.health.user.entity.UcUserSignInInfoEntity;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/10/21 19:17
 */
public interface IUcUserSignInfoService extends IService<UcUserSignInInfoEntity> {
    UcUserSignInfoResponse saveSignInfo(UcUserSignInfoRequest entity);
}
