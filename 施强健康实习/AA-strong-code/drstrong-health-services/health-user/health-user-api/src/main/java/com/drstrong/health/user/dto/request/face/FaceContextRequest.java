package com.drstrong.health.user.dto.request.face;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/7 10:34
 */
@Data
public class FaceContextRequest implements Serializable {
    private static final long serialVersionUID = -6065430159301514540L;

    private Long ucUserId;
    private String name;
    private String idNo;
    @NotNull
    private Integer role;
    @NotNull
    private Integer faceSceneSwitch;
}
