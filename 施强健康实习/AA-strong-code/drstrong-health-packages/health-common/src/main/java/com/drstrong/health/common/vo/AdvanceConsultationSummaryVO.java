package com.drstrong.health.common.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/5/6 10:51
 * @ClassName: AdvanceConsultationSummaryVO
 * @Description : 预问诊小结VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class AdvanceConsultationSummaryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用药状态 0：未服用 1：服用中 2:疗程即将结束 3:疗程已结束
     */
    @ApiModelProperty(value = "用药状态 0:未服用 1:服用中 2:疗程即将结束 3:疗程已结束")
    private Integer medicationStatus;

    /**
     * 用药清单
     */
    @ApiModelProperty(value = "用药清单")
    private List<String> medicationSituation;

    /**
     * 用药补充说明
     */
    @ApiModelProperty(value = "用药补充说明")
    private List<String> medicationSupplementDescribe;

    @ApiModelProperty("用药说明")
    private String medicationSupplementDescribeStr;
}
