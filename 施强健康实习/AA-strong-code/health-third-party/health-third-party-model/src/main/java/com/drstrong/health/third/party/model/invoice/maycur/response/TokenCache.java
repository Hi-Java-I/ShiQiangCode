package com.drstrong.health.third.party.model.invoice.maycur.response;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/09/06 20:15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenCache {

    private String entCode;

    private String tokenId;

    private String refreshTokenId;

    public boolean isIllegal() {
        return CharSequenceUtil.isBlank(tokenId) || CharSequenceUtil.isBlank(entCode);
    }
}
