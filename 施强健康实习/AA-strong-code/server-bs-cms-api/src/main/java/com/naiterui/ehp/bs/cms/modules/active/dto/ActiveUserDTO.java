package com.naiterui.ehp.bs.cms.modules.active.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zws
 * 用于接收友盟返回信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActiveUserDTO {
    private List<ActiveUserInfoDTO> activeUserInfo;
}
