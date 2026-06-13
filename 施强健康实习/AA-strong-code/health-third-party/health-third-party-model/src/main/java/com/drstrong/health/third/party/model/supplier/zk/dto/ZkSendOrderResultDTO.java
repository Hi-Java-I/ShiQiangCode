package com.drstrong.health.third.party.model.supplier.zk.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description ZkSendOrderResultDTO
 * @since 2023/9/11
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("振康订单推送的返回值")
public class ZkSendOrderResultDTO implements Serializable {

    private static final long serialVersionUID = 1979328194986975946L;

    /**
     * 返回码：0为正常,1参数异常,2订单已存在
     */
    private String code;

    /**
     * 提示信息：下单成功；订单已存在，请勿重复下单；签名验证不通过，请检查参数！
     */
    private String msg;
}
