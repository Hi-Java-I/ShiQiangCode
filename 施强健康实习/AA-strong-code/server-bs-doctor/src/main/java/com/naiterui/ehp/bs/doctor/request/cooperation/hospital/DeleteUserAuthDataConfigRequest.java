package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DeleteUserAuthDataConfigRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 中台用户id集合列表
     */
    private List<Long> ucUserIdList;
}
