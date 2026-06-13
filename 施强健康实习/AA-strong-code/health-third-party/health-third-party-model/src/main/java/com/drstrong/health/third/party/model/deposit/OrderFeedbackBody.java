package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author xieYueFeng
 * @Date 2022/08/19/10:01
 */
@Data
public class OrderFeedbackBody implements Serializable {
    private static final long serialVersionUID = 6218254346304434160L;
    private List<OrderFeedback> orderFeedback;
}
