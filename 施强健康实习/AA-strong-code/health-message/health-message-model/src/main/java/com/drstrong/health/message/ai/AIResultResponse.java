package com.drstrong.health.message.ai;

import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/7/6
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIResultResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("结果")
    private String result;

    @ApiModelProperty("前端标识")
    private String uui;

    @ApiModelProperty("倒计时")
    private Long ddl;

    private Integer accountType;

    private String content;

    private Date createAt;

    private Long createBy;

    private String accountTypeStr;

    @ApiModelProperty("ai流式问答是否结束")
    private Boolean end;

    public AIResultResponse(String result, String uui, Long ddl, Integer role) {
        this.result = result;
        this.uui = uui;
        this.ddl = ddl;
        this.createAt = DateUtil.date();
        this.createBy = 0L;
    }

    public String getAccountTypeStr() {
        return AccountTypeEnum.getDescriptionByValue(accountType);
    }

    public String getContent() {
        return result;
    }
}
