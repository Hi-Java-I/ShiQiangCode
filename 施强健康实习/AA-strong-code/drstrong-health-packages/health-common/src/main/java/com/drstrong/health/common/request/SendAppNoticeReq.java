package com.drstrong.health.common.request;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.NoticeTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description SendAppNoticeReq
 * @since 2025/3/13
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SendAppNoticeReq implements Serializable {

    @ApiModelProperty("是否是加入项目的通知")
    @Builder.Default
    private Boolean joinProjectFlag = Boolean.FALSE;

    @ApiModelProperty("用户类型:AccountTypeEnum")
    @Builder.Default
    private Integer userType = AccountTypeEnum.DOCTOR.getValue();

    @ApiModelProperty("用户UCID")
    private List<Long> ucUserIds;

    @ApiModelProperty("通知类型(NoticeTypeEnum)")
    @Builder.Default
    private Integer noticeType = NoticeTypeEnum.PROJECT_JOIN.getType();

    @ApiModelProperty("业务ID (项目ID)")
    private Long bussinessId;

    @ApiModelProperty("操作人UCID")
    private Long operator;

}
