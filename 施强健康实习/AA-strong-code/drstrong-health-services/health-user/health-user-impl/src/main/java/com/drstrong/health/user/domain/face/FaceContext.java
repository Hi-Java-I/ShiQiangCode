package com.drstrong.health.user.domain.face;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/7 10:33
 */
@Data
public class FaceContext implements Serializable {
    private static final long serialVersionUID = 7351652207980639082L;

    private Long ucUserId;

    private Integer role;

    private String name;

    private String idNo;

    private Integer faceSceneSwitch;

    public boolean isLegal() {
        return null != ucUserId && null != role && null != faceSceneSwitch;
    }

    public boolean isCustomUserInfo() {
        return CharSequenceUtil.isNotEmpty(name) && CharSequenceUtil.isNotEmpty(idNo);
    }

}
