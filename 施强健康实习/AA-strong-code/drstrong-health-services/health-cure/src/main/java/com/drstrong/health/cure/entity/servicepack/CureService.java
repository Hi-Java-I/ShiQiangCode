package com.drstrong.health.cure.entity.servicepack;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 *服务entity 服务模板，后续可以考虑医院手动添加，到时候再加字段
 * @author xialiang
 * @Description
 * @date Created in 10:05 2021/9/7
 */
@Data
@Accessors(chain = true)
@TableName("cure_service")
public class CureService {
    @TableId(value = "id",type = IdType.ID_WORKER)
    private Long id;
    /**
     * 服务名称
     */
    private String serviceName;
    /**
     *服务价格 后续可能要抽出去和医院关联
     */
    private Integer servicePrice;
    /**
     *服务描述
     */
    private String description;
    /**
     * 默认服务次数
     */
    private Integer quantityOfService;
    /**
     * 服务类别 1 问诊服务 2 预约服务 3 检查服务 4 诊疗服务 5 诊后指导服务 6 健康管理服务',
     */
    private Integer category;
}
