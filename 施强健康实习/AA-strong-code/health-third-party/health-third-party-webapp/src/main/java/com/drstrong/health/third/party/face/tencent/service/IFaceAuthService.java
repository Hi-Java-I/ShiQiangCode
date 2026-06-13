package com.drstrong.health.third.party.face.tencent.service;

import com.drstrong.health.third.party.face.tencent.domain.TicketCache;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/9 17:06
 */
public interface IFaceAuthService {
    TicketCache getAccessToken();

    TicketCache refreshToken();
}
