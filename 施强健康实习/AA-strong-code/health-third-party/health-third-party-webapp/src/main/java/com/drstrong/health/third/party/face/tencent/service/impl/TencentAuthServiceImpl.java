package com.drstrong.health.third.party.face.tencent.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.third.party.face.tencent.cache.TencentCacheManager;
import com.drstrong.health.third.party.face.tencent.domain.TicketCache;
import com.drstrong.health.third.party.face.tencent.dto.response.AccessTokenResponse;
import com.drstrong.health.third.party.face.tencent.dto.response.Ticket;
import com.drstrong.health.third.party.face.tencent.dto.response.TicketResponse;
import com.drstrong.health.third.party.face.tencent.service.IFaceAuthService;
import com.drstrong.health.third.party.face.tencent.utils.TencentRequestUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/10/31 14:10
 */
@Service
@Slf4j
public class TencentAuthServiceImpl implements IFaceAuthService {
    @Resource
    private TencentCacheManager tencentCacheManager;
    @Resource
    private TencentRequestUtil tencentRequestUtil;

    @Override
    public TicketCache getAccessToken() {
        TicketCache ticketCache = tencentCacheManager.getTicket();
        return null == ticketCache || ticketCache.isIllegal() ? refreshToken() : ticketCache;
    }

    @Override
    public TicketCache refreshToken() {
        AccessTokenResponse accessToken = tencentRequestUtil.getToken();
        TicketResponse signTicket = tencentRequestUtil.getSignTicket(Optional.ofNullable(accessToken).map(AccessTokenResponse::getAccessToken).orElse(CharSequenceUtil.EMPTY));
        TicketCache newTicketCache = new TicketCache(Optional.ofNullable(accessToken).map(AccessTokenResponse::getAccessToken).orElse(CharSequenceUtil.EMPTY),
                Optional.ofNullable(signTicket).map(TicketResponse::getTickets).map(x -> x.get(0)).map(Ticket::getValue).orElse(CharSequenceUtil.EMPTY));
        tencentCacheManager.setTicket(newTicketCache);
        return newTicketCache;
    }
}
