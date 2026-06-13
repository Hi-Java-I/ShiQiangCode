package com.drstrong.health.common.vo.user;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName ActivityItemBusinessVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/21 18:41
 */
@Data
public class ActivityItemBusinessVO implements Serializable {
    private static final long serialVersionUID = 202503211809523523L;
    /**
     * 商品code
     */
    private List<String> skuBusinessCode;
    /**
     * 商品名称
     */
    private List<String> skuBusinessName;
}
