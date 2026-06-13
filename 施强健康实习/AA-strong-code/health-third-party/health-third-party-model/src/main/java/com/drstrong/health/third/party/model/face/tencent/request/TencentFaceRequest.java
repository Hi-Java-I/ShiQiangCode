package com.drstrong.health.third.party.model.face.tencent.request;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/10/31 11:15
 */
@Data
public class TencentFaceRequest implements Serializable {
    private static final long serialVersionUID = 4575029494179166929L;

    // 订单号，字母/数字组成的字符串，由合作方上送，每次唯一，不能超过32位
    private String orderNo;

    // 姓名
    private String name;

    // 证件号码
    private String idNo;

    // 用户ID
    private String userId;

    // 比对源照片
    private String sourcePhotoStr;

    // 比对源照片类型
    private String sourcePhotoType;
}
