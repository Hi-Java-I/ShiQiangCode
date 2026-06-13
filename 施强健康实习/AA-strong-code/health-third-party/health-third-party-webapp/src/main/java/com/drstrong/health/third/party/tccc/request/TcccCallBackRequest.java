package com.drstrong.health.third.party.tccc.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @Author zkp
 * @Date 2023 02 23 10 58
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TcccCallBackRequest {

    private String action;

    private Map<String, Object> params;

}
