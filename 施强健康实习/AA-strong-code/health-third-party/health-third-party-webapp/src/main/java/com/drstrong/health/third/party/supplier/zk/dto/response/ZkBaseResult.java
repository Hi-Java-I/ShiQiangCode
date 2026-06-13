package com.drstrong.health.third.party.supplier.zk.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/7/12 11:29
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("振康的公共响应值")
public class ZkBaseResult<T> implements Serializable {
    private static final long serialVersionUID = 1979328194986975946L;
    /**
     * 返回码：0为正常，1 参数异常 2 订单已存在 1 其他异常
     */
    private String code;

    /**
     * 提示信息：下单成功；订单已存在，请勿重复下单；签名验证不通过，请检查参数！
     */
    private String msg;

    /**
     * 返回值
     */
    private List<T> data;
}
