package com.naiterui.ehp.bs.cms.modules.dataCenter.service.impl;


import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.naiterui.ehp.bp.domain.DrTeam;
import com.naiterui.ehp.bp.domain.DrTeamMember;
import com.naiterui.ehp.bs.cms.modules.app.vo.FeedbackVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.DataAnalyMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.DrTeamMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.DrTeamMemberMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.TeamDataService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.DrTeamVO;
import io.jsonwebtoken.lang.Collections;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class TeamDataServiceImpl implements TeamDataService {

    @Resource
    private DrTeamMapper drTeamMapper;

    @Resource
    private DataAnalyMapper dataAnalyMapper;

    @Resource
    private DrTeamMemberMapper drTeamMemberMapper;

    @Override
    public void output(String startDate, String endDate, HttpServletResponse response) throws IOException {
        //查询所有团队
        QueryWrapper<DrTeam> objectQueryWrapper = new QueryWrapper<>();
        List<DrTeam> drTeams = drTeamMapper.selectList(objectQueryWrapper);
        List<DrTeamVO> drTeamVOS = new ArrayList<>();
        for (DrTeam drTeam : drTeams)
        //查询团队成员
        {
            QueryWrapper<DrTeamMember> drTeamMemberQueryWrapper = new QueryWrapper<>();
            drTeamMemberQueryWrapper.eq("team_id", drTeam.getId());
            List<DrTeamMember> drTeamMembers = drTeamMemberMapper.selectList(drTeamMemberQueryWrapper);
            DrTeamVO drTeamVO = new DrTeamVO();
            drTeamVO.setId(drTeam.getId());
            drTeamVO.setRecommendCount(0);
            drTeamVO.setBugCount(0);
            drTeamVO.setSales(BigDecimal.ZERO);
            //团队有成员的话 查询遍历团队数据
            if (!Collections.isEmpty(drTeamMembers)) {
                for (DrTeamMember drTeamMember : drTeamMembers) {
                    //查询处方数和已购处方数
                    DrTeamVO teamVO = dataAnalyMapper.selectRecommendCount(drTeamMember.getDoctorId(),drTeamMember.getCreatedAt());
                    if(teamVO!=null){
                        drTeamVO.setBugCount(drTeamVO.getBugCount()+teamVO.getBugCount());
                        drTeamVO.setRecommendCount(drTeamVO.getRecommendCount()+teamVO.getRecommendCount());
                    }
                    //销售额
                    BigDecimal sales=dataAnalyMapper.selectSales(startDate, endDate, drTeamMember.getDoctorId(),drTeamMember.getCreatedAt());
                    if(sales!=null){
                        drTeamVO.setSales(drTeamVO.getSales().add(sales));
                    }
                }
            }
            drTeamVOS.add(drTeamVO);

        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("团队数据金额", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), DrTeamVO.class).sheet("团队数据金额").doWrite(drTeamVOS);

    }


}
