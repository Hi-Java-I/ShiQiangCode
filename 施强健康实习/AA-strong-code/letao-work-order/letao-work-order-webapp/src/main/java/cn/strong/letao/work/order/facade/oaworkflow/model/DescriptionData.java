package cn.strong.letao.work.order.facade.oaworkflow.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author zsc
 * @date 2025/10/16 11:28
 * @describe 描述控件的data
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DescriptionData implements Serializable {
    private static final long serialVersionUID = 5423974904468377617L;

    /**
     * 值
     */
    private String text;

    /**
     * 链接
     */
    private String url;

}
