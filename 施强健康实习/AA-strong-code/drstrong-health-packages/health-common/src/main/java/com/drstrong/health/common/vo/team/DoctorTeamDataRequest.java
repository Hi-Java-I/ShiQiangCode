package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/13
 */
@Data
@ApiModel("医生团队数据入参")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamDataRequest extends TeamDataRequest {

    public static final int SORT_DEFAULT = 0;
    public static final int SORT_ASC = 1;
    public static final int SORT_DESC = 2;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生团队ID")
    private Long teamId;

    @ApiModelProperty(value = "医生ucIDs")
    private List<Long> ucDoctorIds;

    @ApiModelProperty(value = "医生ids")
    private List<Long> doctorIds;

    @ApiModelProperty(value = "自定义筛选开始时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty(value = "自定义筛选结束时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty(value = "排序：0 默认  1-升序  2-倒序")
    private Integer sort = 0;

    @ApiModelProperty(value = "ck库名", hidden = true)
    private String dwFiveItemDataLibrary;

    @ApiModelProperty(value = "ehp库名", hidden = true)
    private String ehpLibrary;

    public void dealDbEnv(String dwFiveItemDataLibrary, String ehpLibrary) {
        this.dwFiveItemDataLibrary = dwFiveItemDataLibrary;
        this.ehpLibrary = ehpLibrary;
    }

    /**
     * 重写toString 方法, 将继承对象也打印
     */
    @Override
    public String toString() {
        return "DoctorTeamDataRequest{" +
                "doctorId=" + doctorId +
                ", teamId=" + teamId +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", sort=" + sort +
                ", ucDoctorIds=" + ucDoctorIds +
                ", statTypes=" + super.getStatTypes() +
                ", dataType=" + super.getDataType() +
                ", dateType=" + super.getDateType() +
                ", super=" + super.toString() +
                '}';
    }

}
