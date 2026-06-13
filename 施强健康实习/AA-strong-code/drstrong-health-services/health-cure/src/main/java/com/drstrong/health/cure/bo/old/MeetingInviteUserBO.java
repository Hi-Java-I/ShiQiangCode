package com.drstrong.health.cure.bo.old;

import com.drstrong.health.common.enums.UserTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class MeetingInviteUserBO {

    private Long ucUserId;

    private UserTypeEnum userType;

    private String emUserId;

    private String name;

    private String avatar;

}
