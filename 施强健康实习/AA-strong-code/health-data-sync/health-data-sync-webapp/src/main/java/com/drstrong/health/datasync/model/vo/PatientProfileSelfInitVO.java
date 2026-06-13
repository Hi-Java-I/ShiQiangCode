package com.drstrong.health.datasync.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Data
@Accessors(chain = true)
@ApiModel
public class PatientProfileSelfInitVO {

    public static final int HANDLE_TYPE_QUERY = 0;
    public static final int HANDLE_TYPE_HANDLE = 1;

    public static final int BREAK_TYPE_NONE_TO_UPDATE = 0;
    public static final int BREAK_TYPE_UPDATE_NONE = 0;
    public static final int BREAK_TYPE_OVER_NUM = 1;
    public static final int BREAK_TYPE_OVER_TIMES = 2;
    public static final int BREAK_TYPE_STOP = 3;


    @ApiModelProperty("待处理表名")
    private String tableName = "patient_profile";

    @ApiModelProperty("处理类型 0-查询  1-处理业务")
    private Integer handleType;

    @ApiModelProperty("0-只查询不更新 1-更新数据")
    private Integer updateFlag;

    @ApiModelProperty("待处理数")
    private Long toUpdateCount;

    @ApiModelProperty("覆盖批量处理的size")
    private Integer patientProfileBatchSize;

    @ApiModelProperty("另一种方式过滤后的待处理数")
    private Integer toUpdateCountFilter;

    @ApiModelProperty("已处理数")
    private Long updatedCount;

    @ApiModelProperty("本次处理成功数")
    private Integer handleSuccessCount;

    @ApiModelProperty("本次处理失败数")
    private Integer handleFailCount;

    @ApiModelProperty("最终需要处理的数量")
    private Integer finalToUpdateCount;

    @ApiModelProperty("计算需要批量处理的次数")
    private Integer calculatedHandleTimes;

    @ApiModelProperty("实际批量处理的次数")
    private Integer actualHandleTimes;

    @ApiModelProperty("结束类型：0 无待处理数据结束  1 更新总数量超过待处理数量时跳出  2 处理总次数大于应该处理次数时跳出")
    private Integer endType;

    @ApiModelProperty("失败原因")
    List<String> failDetails = new ArrayList<>();

    @ApiModelProperty("返回数据")
    List<Long> dataInfo = new ArrayList<>();

}
