package com.drstrong.health.third.party.model.deposit;

import com.drstrong.health.third.party.model.supplier.zk.dto.ZkOrderInfoDTO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description ZkOrderResult
 * @since 2023/9/12
 */
@Data
public class ZkOrderResult implements Serializable {

    private static final long serialVersionUID = -1010083139314729247L;

    private String msg;

    private String code;

    private List<ZkOrderInfoDTO> data;
}
