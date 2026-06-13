package com.drstrong.health.user.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Author andy
 * @CDate 2025/4/15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContractSceneRequest {

    private Integer sceneCode;
    private List<Long> ucUserIds;
}