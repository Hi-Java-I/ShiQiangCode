package com.drstrong.health.user.domain.face;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/7 11:45
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class IdentityContext implements Serializable {

    private static final long serialVersionUID = 7514318805797037753L;

    private String name;

    private String idNo;

    public boolean isIllegal() {
        return CharSequenceUtil.isEmpty(name) || CharSequenceUtil.isEmpty(idNo);
    }
}
