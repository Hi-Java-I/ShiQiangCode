package cn.strong.letao.work.order.model.request.health;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("添加健康待办/消息请求")
public class BacklogRequest {

    @ApiModelProperty("健康医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("业务类型：1-待办；2-消息")
    private Integer businessType;

    @ApiModelProperty("通用待办请求")
    private GenericBacklogRequest genericBacklogRequest;

    @Data
    @ApiModel("通用待办请求类")
    public static class GenericBacklogRequest {

        @ApiModelProperty(value = "待办类型，固定传12-乐桃学院待办", required = true)
        private Integer backlogType = 12;

        @ApiModelProperty(value = "业务类型，固定传12-乐桃学院回调", required = true)
        private Integer backlogBusinessType = 12;

        @ApiModelProperty(value = "关联的业务ID", required = true)
        private String businessId;

        @ApiModelProperty(value = "操作类型：80—生成乐桃学院待办；81—完成/关闭乐桃学院待办；82—失效乐桃学院待办", required = true)
        private Integer backlogOperation;

        @ApiModelProperty(value = "待办标题，最长长度50字符")
        private String backlogTitle;

        @ApiModelProperty(value = "待办子标题，最长长度50字符")
        private String backlogSubTitle;

        @ApiModelProperty(value = "待办内容，最长长度255字符")
        private String backlogContent;

        @ApiModelProperty(value = "跳转链接")
        private String backlogUrl;

        @ApiModelProperty(value = "过期时间")
        private String expiredTime;

        @ApiModelProperty(value = "备注")
        private String remark;
    }
}