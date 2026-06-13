package com.drstrong.health.third.party.face.tencent.domain;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/10/31 14:15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketCache {
    private String accessToken;

    private String ticket;

    public boolean isIllegal() {
        return CharSequenceUtil.isBlank(accessToken) || CharSequenceUtil.isBlank(ticket);
    }
}
