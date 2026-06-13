package com.drstrong.health.datasync.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor  // 添加无参构造函数
@AllArgsConstructor // 添加全参构造函数
@ApiModel
public class SaveOrUpdateProfileSelfDTO {

    public static final long serialVersionUID = 1L;

    /**
     * 是否加锁控制并发  如果 mq消费 则不需要加锁  如果一次性处理数据  则需要加锁
     */
    public static final Integer LOCK_FLAG_NO = 0;
    public static final Integer LOCK_FLAG_YES = 1;
    public static final int BUSINESS_TYPE_COUNT = 0;
    public static final int BUSINESS_TYPE_DATA = 1;
    public static final int BUSINESS_TYPE_HANDLE = 2;

    @ApiModelProperty("ucPatientIds")
    private List<Long> ucPatientIds;

    @ApiModelProperty("获取数据类型：0-接口传参 1-从缓存中获取")
    @NotNull(message = "获取数据类型字段不能为空")
    private Integer ucPatientIdType;

    @ApiModelProperty("权限字段")
    @NotEmpty(message = "权限字段字段不能为空")
    private String permission;

    @ApiModelProperty("是否加锁 0-不加锁 1-加锁控制并发  PS：如果用于 mq消费 则不需要加锁  如果一次性处理数据  则需要加锁  默认批处理数据")
    @NotNull(message = "是否加锁字段不能为空")
    private Integer lockFlag = 1;

    @ApiModelProperty("0-查询待处理数量 1-查询待处理数据 2-处理saveOrUpdate业务")
    @NotNull(message = "业务类型字段不能为空")
    private Integer businessType;

}
