package com.drstrong.health.third.party.invoice.maycur.dto.response;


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
public class TokenResponse {

    private String entCode;

    private String tokenId;

    private String refreshTokenId;

    private String name;
}
