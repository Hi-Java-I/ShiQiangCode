package com.naiterui.ehp.bs.emr.dto;


import com.drstrong.health.common.utils.FileUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.emr.dto.request.SimpleIdRequest;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UploadChecklistDTO extends SimpleIdRequest {

    @ApiModelProperty(value = "检查单图片列表")
    private List<String> urls;

    @ApiModelProperty(value = "群聊ID")
    @NotNull(message = "群聊id不能为空")
    private String groupId;

    @ApiModelProperty(value = "患者姓名")
    private String ucPatientName;

    @ApiModelProperty(value = "来源(1-医助，2-BD,5-辅助账号)")
    @NotNull(message = "来源不能为空")
    private Integer source;

    @ApiModelProperty("检查单文件信息")
    private List<PatientDisease.FileVO> urlList;

    /**
     * 处理路径
     */
    public void dealUrl(String filePrefix) {
        List<String> fileUrls = Optional.ofNullable(this.urls).orElse(new ArrayList<>());
        List<PatientDisease.FileVO> fileVOList = Optional.ofNullable(this.urlList).orElse(new ArrayList<>());
        for (String fileUrl : fileUrls) {
            PatientDisease.FileVO fileVO = new PatientDisease.FileVO();
            fileVO.setFilePath(fileUrl);
            fileVO.setFileName(FileUtil.getDefaultName(fileUrl));
            fileVOList.add(fileVO);
        }
        for (PatientDisease.FileVO fileVO : fileVOList) {
            String filePath = Optional.ofNullable(fileVO.getFilePath())
                    .map(x -> x.replace(filePrefix, "")).orElse("");
            fileVO.setFilePath(filePath);
        }
        // 这个没有域名
        this.setUrlList(fileVOList);

        fileUrls = fileVOList.stream().map(PatientDisease.FileVO::getFilePath)
                .map(x -> filePrefix + x).collect(Collectors.toList());
        // 这个有域名
        this.setUrls(fileUrls);
    }

}
