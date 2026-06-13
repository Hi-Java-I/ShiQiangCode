package com.naiterui.ehp.bs.doctor.vo;

import lombok.Builder;
import lombok.Data;

/**
 * @author guoyongxiang
 * @date 2020/6/17 15:28
 * @since 1.0.0
 */
@Builder
@Data
public class TencentFaceAuthStatsuVO {

    private String msg;
    private Boolean status;
}
