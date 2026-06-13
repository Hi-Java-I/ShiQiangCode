package cn.strong.letao.work.task.pojo;

import cn.strong.letao.work.task.entity.TaskServiceConfig;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;

/**
 * <p>
 * 入驻服务系统配置表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
@Data
public class TaskServiceConfigPO {

    private static final long serialVersionUID=1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 服务名称
     */
    private String serviceName;

    /**
     * 服务信息;[{"url":"xxxx","other":"xxx"},]
     */
    private ServiceInfo serviceInfo;

    /**
     * 是否启用
     */
    private Boolean isEnabled;

    /**
     * 分类
     */
    private Integer type;

    /**
     * 备注
     */
    private String description;

    /**
     * 机构ID
     */
    private Long orgRootId;

    /**
     * 系统来源
     */
    private Long systemId;


    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdOn;

    /**
     * 更新人
     */
    private Long modifiedBy;

    /**
     * 更新时间
     */
    private LocalDateTime modifiedOn;

    /**
     * 是否删除(0: 正常; 1: 删除)
     */
    private Boolean isDeleted;

    public static TaskServiceConfigPO dtoToEntity(TaskServiceConfig taskServiceConfig) {
        TaskServiceConfigPO taskServiceConfigPO = new TaskServiceConfigPO();
        BeanUtils.copyProperties(taskServiceConfig, taskServiceConfigPO,new String[]{"serviceInfo"});
        ServiceInfo parse = (ServiceInfo) JSON.parse(taskServiceConfig.getServiceInfo());
        taskServiceConfigPO.setServiceInfo(parse);
        return taskServiceConfigPO;
    }
    public static TaskServiceConfig entityToDto(TaskServiceConfigPO taskServiceConfigPO) {
        TaskServiceConfig taskServiceConfig = new TaskServiceConfig();
        BeanUtils.copyProperties(taskServiceConfigPO,taskServiceConfig,new String[]{"serviceInfo"});
        String parse = JSON.toJSONString(taskServiceConfig.getServiceInfo());
        taskServiceConfig.setServiceInfo(parse);
        return taskServiceConfig;
    }
}
