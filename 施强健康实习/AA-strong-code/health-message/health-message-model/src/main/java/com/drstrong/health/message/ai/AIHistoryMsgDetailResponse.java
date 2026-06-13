package com.drstrong.health.message.ai;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import lombok.Data;

import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/9/5 13:58
 */
@Data
public class AIHistoryMsgDetailResponse {
    private String uui;

    private String content;

    private Long ucUserId;

    private Integer accountType;

    private Date createAt;

    private Long createBy;

    private Date updateAt;

    private Long updateBy;

    private Integer delFlag;

    private Integer aiStyle;

    public static AIHistoryMsgDetailResponse buildSystemDefault() {
        AIHistoryMsgDetailResponse result = new AIHistoryMsgDetailResponse();
        result.setUcUserId(0L);
        result.setAccountType(AccountTypeEnum.SYSTEM.getValue());
        result.setCreateAt(DateUtil.date());
        result.setCreateBy(0L);
        result.setUpdateAt(DateUtil.date());
        result.setUpdateBy(0L);
        result.setDelFlag(YesNoEnum.NO.getValue());
        return result;
    }
}
