package com.drstrong.health.third.party.face.tencent.dto.response;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/1 18:03
 */
@Data
public class TicketResponse extends TencentResult<Void> implements Serializable {
    private static final long serialVersionUID = -5505356536227639288L;

    private List<Ticket> tickets;
}
