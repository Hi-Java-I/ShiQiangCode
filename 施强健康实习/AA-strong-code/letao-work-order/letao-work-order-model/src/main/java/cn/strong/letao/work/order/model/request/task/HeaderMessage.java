package cn.strong.letao.work.order.model.request.task;

import lombok.Data;

/**
 * 请求头参数
 * @author szz
 * @date 2023/4/14 11:10
 */
@Data
public class HeaderMessage {

    private TaskAuthInfo taskAuthInfo;

    private TaskConfig taskConfig;
}
