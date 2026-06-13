package com.naiterui.ehp.bs.recommend.dto.diagnosis;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/5/18 9:40
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class WesternDiagnosisSyncToEsDTO {

    /**
     * 是否需要删除老数据，用于重复导入的场景
     * <p> 1-需要，其它值-不需要 </>
     */
    private Integer needDelOldData;

    /**
     * 手动指定需要导入的诊断id，用于失败的场景下，单独导入某一部分数据
     */
    private Set<Long> syncIds;
}
