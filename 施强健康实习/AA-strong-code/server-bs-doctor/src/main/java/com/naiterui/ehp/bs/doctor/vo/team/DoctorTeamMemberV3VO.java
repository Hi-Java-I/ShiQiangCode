package com.naiterui.ehp.bs.doctor.vo.team;

import com.naiterui.ehp.bs.doctor.vo.DrTeamMemberVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author zkp
 * @Date 2023/3/9 16:50
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DoctorTeamMemberV3VO {

    public static final int DESC_ORDER = 2;

    /**
     * 团长、管理员、上级专家
     */
    private List<DrTeamMemberVO> managers;


    /**
     * 成员
     */
    private List<DrTeamMemberVO> members;


    /**
     * 成员数量
     */
    private Integer memberSize;

}
