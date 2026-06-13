package com.naiterui.ehp.bs.recommend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/8/12 19:35
 * @ClassName: XuFangRemindBacklogDTO
 * @Description : 续方提醒患者待办DTO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("续方提醒患者待办DTO")
public class XuFangRemindBacklogDTO {

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("治疗方案父SN")
    private String parentInstanceSn;

    @ApiModelProperty("治疗方案最晚用药结束时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date maxEndTime;

    @ApiModelProperty("治疗方案最晚用药周期")
    private Integer maxPostsNum;

    public String getMaxEndTimeString() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(maxEndTime);
    }
}
