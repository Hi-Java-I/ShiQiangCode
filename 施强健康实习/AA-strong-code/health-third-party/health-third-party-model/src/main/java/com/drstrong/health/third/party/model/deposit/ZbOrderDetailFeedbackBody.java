package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;

/**
 * huangpeng
 * 2023/6/13 19:34
 */
@Data
public class ZbOrderDetailFeedbackBody implements Serializable {

    private static final long serialVersionUID = 5617312891479576114L;

    private ZbOrderFeedback OrderFeedback;
}
