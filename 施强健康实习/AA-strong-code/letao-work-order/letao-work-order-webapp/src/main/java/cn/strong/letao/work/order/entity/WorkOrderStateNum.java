package cn.strong.letao.work.order.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/26 14:50.
 */
@Data
public class WorkOrderStateNum implements Serializable {
    private Integer state;
    private Integer num;
}
