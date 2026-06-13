package cn.strong.letao.work.task.pojo;

import com.alibaba.fastjson.JSON;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ServiceInfo {
    /**
     * 目前无
     *  @ApiModelProperty(name = "子服务集")
     *  private List<ServiceInfo> subService;
     */
    @ApiModelProperty(name = "服务路由")
    private String url;
    @ApiModelProperty(name = "服务ID")
    private Long serviceId;
    @ApiModelProperty(name = "服务名称")
    private String serviceName;

    public static ServiceInfo dtoToEntity(String dto) {
        return (ServiceInfo) JSON.parse(dto);
    }
}
