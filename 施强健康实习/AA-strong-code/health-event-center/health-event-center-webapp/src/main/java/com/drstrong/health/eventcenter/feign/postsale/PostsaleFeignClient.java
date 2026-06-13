package com.drstrong.health.eventcenter.feign.postsale;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.payment.mq.model.RefundNotifyBusinessMsg;
import com.drstrong.health.postsale.mq.model.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/4
 */
@FeignClient(name = ServiceNameConstants.POSTSALE,url = "${feign.url.postsale}")
public interface PostsaleFeignClient {

    @PostMapping("/inner/postsale/order/messageCommonConsumer")
    void messageCommonConsumer(@RequestBody MessageCommonEvent message);
    @PostMapping("/inner/postsale/order/logConsumer")
    void logConsumer(@RequestBody PostsaleLogMqEvent message);
    @PostMapping("/inner/postsale/order/postsaleRefundConsumer")
    void postsaleRefundConsumer(@RequestBody RefundNotifyBusinessMsg message);
    @PostMapping("/inner/postsale/order/prescriptionPostsaleStatusConsumer")
    void prescriptionPostsaleStatusConsumer(@RequestBody PrescriptionPostsaleStatusMqEvent message);
    @PostMapping("/inner/postsale/order/receivedConsumer")
    void receivedConsumer(@RequestBody ReceivedMqEvent message);
    @PostMapping("/inner/postsale/order/refundConfirmConsumer")
    void refundConfirmConsumer(@RequestBody RefundConfirmMqEvent message);
}
