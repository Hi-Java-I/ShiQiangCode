package cn.strong.letao.work.order.model.request.query;

import cn.strong.common.base.SortedPageRequest;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/11/5 16:40
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("查询BD工单分页请求")
public class QueryBdWorkOrderPageReq extends SortedPageRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty(value = "机构id：1-施强健康")
    private Integer tenantId;

    @ApiModelProperty(value = "关联健管工单id")
    private Long parentId;

    @ApiModelProperty(value = "健管关联的BD工单id")
    private Long bdWorkOrderId;

    @ApiModelProperty(value = "erpSn")
    private String erpSn;

    @ApiModelProperty(value = "erpSnList")
    private List<String> erpSnList;

    /**
     * 该字段健康那边当前端入参使用，不作为查询条件
     */
    @ApiModelProperty(value = "BD姓名")
    private String ucBdName;

    @ApiModelProperty(value = "工单业务类型")
    private Integer businessType;

    @ApiModelProperty(value = "创建时间-开始")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdOnFrom;

    @ApiModelProperty(value = "创建时间-结束")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdOnTo;

}
