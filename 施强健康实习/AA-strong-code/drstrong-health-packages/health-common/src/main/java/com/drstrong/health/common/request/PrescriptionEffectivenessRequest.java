package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Arrays;
import java.util.List;

@Data
@ApiModel("处方有效率相关查询")
public class PrescriptionEffectivenessRequest {
    @ApiModelProperty(value = "用药周期ID")
    private Long medicationScheduleId;
    @ApiModelProperty(value = "处方编号")
    private String recommendSerialNumber;
    @ApiModelProperty(value = "用药周期ID List")
    private List<Long> medicationScheduleIdList;
    @ApiModelProperty(value = "处方编号 List")
    private List<String> recommendSerialNumberList;

    /**
     * 0-未判定
     *
     * @see com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum
     */
    @ApiModelProperty(value = "0-未判定")
    public static final int WAIT_ASSERT = 0;

    /**
     * 1-治疗中
     *
     * @see com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum
     */
    @ApiModelProperty(value = "1-治疗中")
    public static final int CURE_ING = 1;

    /**
     * 2-治愈
     *
     * @see com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum
     */
    @ApiModelProperty(value = "2-治愈")
    public static final int CURATIVE = 2;

    /**
     * 3-失访
     *
     * @see com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum
     */
    @ApiModelProperty(value = "3-失访")
    public static final int LOSS_TO_FOLLOW_UP = 3;

    /**
     * 4-无效
     *
     * @see com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum
     */
    @ApiModelProperty(value = "4-无效")
    public static final int CURE_INVALID = 4;

    /**
     * 5-有效
     *
     * @see com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum
     */
    @ApiModelProperty(value = "5-有效")
    public static final int CURE_VALID = 5;

    @ApiModelProperty(value = "已判断类型")
    public static final List<Integer> HAVE_FINAL_RESULT_LIST = Arrays.asList(
            CURE_ING,
            CURATIVE,
            LOSS_TO_FOLLOW_UP,
            CURE_INVALID,
            CURE_VALID
    );

    /**
     * @see com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum
     */
    @ApiModelProperty(value = "最终判定结果: 0-未判定 2-治愈 3-失访 4-无效 5-有效")
    private List<Integer> finalResultList;

}
