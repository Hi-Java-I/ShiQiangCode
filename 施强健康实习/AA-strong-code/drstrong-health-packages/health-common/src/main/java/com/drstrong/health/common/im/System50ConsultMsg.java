package com.drstrong.health.common.im;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客户端接诊/拒诊时，需要问诊id
 *
 * @author lx
 * @date 2022/1/4 16:51
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class System50ConsultMsg extends System50Msg {

    /**
     * 问诊id
     */
    private Long consultId;

}
