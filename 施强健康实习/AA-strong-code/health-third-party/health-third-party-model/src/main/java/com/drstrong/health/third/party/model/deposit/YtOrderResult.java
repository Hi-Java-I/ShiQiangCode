package com.drstrong.health.third.party.model.deposit;

import com.drstrong.health.third.party.model.supplier.yt.dto.YtOrderInfoDTO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description YtOrderResult
 * @since 2023/9/12
 */
@Data
public class YtOrderResult implements Serializable {

    private static final long serialVersionUID = -7408396030298914495L;

    private List<YtOrderInfoDTO> dataList;
}
