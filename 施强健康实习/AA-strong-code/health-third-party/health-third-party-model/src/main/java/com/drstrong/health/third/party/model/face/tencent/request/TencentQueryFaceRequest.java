package com.drstrong.health.third.party.model.face.tencent.request;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/2 14:47
 */
@Data
public class TencentQueryFaceRequest implements Serializable {
    private static final long serialVersionUID = 1119338252873659916L;

    private String orderNo;

    /**
     * 默认返回照片
     */
    private String getFile = "2";

    private String queryVersion;
}
