package com.naiterui.ehp.bs.doctor.vo;

import com.naiterui.ehp.bp.domain.MessageContentExtendDao;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PAMessageVo {
    
    private Long id;
    private String content;
    @ApiModelProperty(value = "标题")
    private String title;
    private String recordUrl;
    private Long surveySendId;
    private Integer surveySendStatus;
    private String surveyName;
    private Integer surveyType;
    private long sysTime;
    private Integer isRead;
    private MessageContentExtendDao contentExtend;
}
