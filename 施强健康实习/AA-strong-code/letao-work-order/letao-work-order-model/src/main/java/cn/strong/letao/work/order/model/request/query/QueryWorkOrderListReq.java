package cn.strong.letao.work.order.model.request.query;

import cn.strong.common.base.SortedPageRequest;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Set;

/**
 * @author Mars
 * @date 2023/11/2 11:55
 */
@Data
@ApiModel("查询工单列表请求")
public class QueryWorkOrderListReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "最多查询的记录数")
    private Integer limit;

    @ApiModelProperty(value = "排序规则")
    private LinkedHashMap<String, SortedPageRequest.Direction> sortMap;

    @ApiModelProperty(value = "排序", hidden = true)
    private String sort;

    @NotNull(message = "机构id不能为空")
    @ApiModelProperty(value = "机构id：1-施强健康")
    private Integer tenantId;

    @ApiModelProperty(value = "工单id列表")
    private Set<Long> ids;

    @ApiModelProperty(value = "工单所属用户id")
    private Long belongUserId;

    @ApiModelProperty(value = "工单所属用户id列表")
    private Set<Long> belongUserIds;

    @ApiModelProperty(value = "工单业务类型")
    private Integer businessType;

    @ApiModelProperty(value = "工单业务类型列表")
    private Set<Integer> businessTypes;

    @ApiModelProperty(value = "工单状态")
    private Integer state;

    @ApiModelProperty(value = "工单状态列表")
    private Set<Integer> states;

    @ApiModelProperty("工单类型：1001-销售；1002-健管")
    private Integer type;

    @ApiModelProperty("工单类型：1001-销售；1002-健管")
    private Set<Integer> types;

    @ApiModelProperty("工单状态标签：1-自动完成；2-健管完成")
    private Integer stateTag;

    @ApiModelProperty(value = "创建时间-开始")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdOnFrom;

    @ApiModelProperty(value = "创建时间-结束")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdOnTo;

    @ApiModelProperty(value = "分配时间-开始")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTimeFrom;

    @ApiModelProperty(value = "分配时间-结束")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTimeTo;

    @ApiModelProperty(value = "处理时间-开始")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime dealTimeFrom;

    @ApiModelProperty(value = "处理时间-结束")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime dealTimeTo;

    @ApiModelProperty(value = "完成时间-开始")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime completeTimeFrom;

    @ApiModelProperty(value = "完成时间-结束")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime completeTimeTo;

    /**
     * 以下为施强健康业务查询条件
     */
    @ApiModelProperty("用户中心患者id")
    private Long ucPatientId;

    @ApiModelProperty("用户中心医生id")
    private Long ucDoctorId;

    @ApiModelProperty("用户中心患者id列表")
    private Set<Long> ucPatientIds;

    @ApiModelProperty("用户中心医生id列表")
    private Set<Long> ucDoctorIds;

    @ApiModelProperty("医患群id")
    private String doctorPatientGroupId;

    @ApiModelProperty("私聊群id")
    private String assistantPatientGroupId;

    @ApiModelProperty("医患群id列表")
    private Set<String> doctorPatientGroupIds;

    @ApiModelProperty("私聊群id列表")
    private Set<String> assistantPatientGroupIds;

    @ApiModelProperty("工单挂起标签：0-不挂起；1-主动挂起；2-自动挂起")
    private Integer suspendTag;

    @ApiModelProperty("工单挂起标签列表")
    private Set<Integer> suspendTags;

    @ApiModelProperty("关联工单标识")
    private Long relationSign;

    /**
     * 以下为施强健康业务查询条件且存储在扩展信息里的字段
     */
    @ApiModelProperty("工单分配标签：1-未处理；2-未处理未完成；3-已处理未完成；")
    private Integer allocateTag;

    @ApiModelProperty("工单分配标签列表")
    private Set<Integer> allocateTags;

    @ApiModelProperty(value = "转交状态 0-未转交，1-转交")
    private Integer transferFlag;

    @ApiModelProperty("导诊咨询群id")
    private String guideConsultGroupId;

    @ApiModelProperty("导诊咨询群id列表")
    private Set<String> guideConsultGroupIds;


}
