package com.drstrong.health.cure.dto.request;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author xushaohua
 * @since 2022/6/29
 */
@Data
@Accessors(chain = true)
public class CureReserveStatusChangeRequest {

    @ApiModelProperty(value = "医生用户中心id 医生处理时必传")
    private Long ucDoctorId;

    @ApiModelProperty(value = "销售erpId 销售处理时必传")
    private String erpId;

    @ApiModelProperty(value = "线下预约挂号id", required = true)
    @NotNull(message = "线下预约挂号id不能为空")
    private Long reserveId;

    @ApiModelProperty(value = "操作类型: 0: 修改预约 1: 确认预约单  2: 取消预约单  3: 确认未就诊  4: 确认已就诊  5: 无需开方  6: 开具处方  ReserveOperationEnum枚举类")
    @NotNull(message = "操作类型不能为空")
    private Integer operatorType;

    @ApiModelProperty(value = "取消理由  或者  未就诊理由")
    private String failReasonContent;

    /**
     * 原因type：0: 正常
     * 取消预约理由：
     * 1 已有其他安排，无法接诊
     * 2 患者计划有变，提出取消
     * 3 其他
     * 未就诊理由：
     * 11：当前时间正在忙，无法接诊
     * 12：患者计划有变，提出取消
     * 13：其他
     */
    @ApiModelProperty(value = "原因type：0: 正常  \n" +
            "取消预约理由：\n" +
            "1 已有其他安排，无法接诊  \n" +
            "2 患者计划有变，提出取消\n" +
            "3 其他\n" +
            "4 健管编辑诊疗记录\n" +
            "5 无需复诊\n" +
            "6 处方作废\n" +
            "未就诊理由：\n" +
            "11：当前时间正在忙，无法接诊  \n" +
            "12：患者计划有变，提出取消\n" +
            "13：其他")
    private Integer failReasonType;

    @ApiModelProperty(value = "身份标识  1 医生，0患者，6销售， 7 医助  不用传", required = false)
    private UserTypeEnum identityType;

    @ApiModelProperty(value = "登录账号的用户中心id  不用传", required = false)
    private Long ucUserId;

    @ApiModelProperty(value = "登录账号的用户类型  不用传", required = false)
    private Integer role;

    @ApiModelProperty("是否AI进来，0-不是 1-是")
    private Integer  aiImport= 0;

    @ApiModelProperty("是否来自AI，0-不是 1-是")
    private Integer sourceFlagAi = 0;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改后的预约时间", required = true)
    private Date reserveDate;

    @ApiModelProperty(value = "原状态", required = false)
    private Integer originalReserveState;
}
