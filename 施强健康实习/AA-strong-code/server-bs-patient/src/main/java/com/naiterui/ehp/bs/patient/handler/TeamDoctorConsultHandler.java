package com.naiterui.ehp.bs.patient.handler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.naiterui.ehp.bs.patient.dto.cure.TeamDoctorConsultDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


@Slf4j
@Component
public class TeamDoctorConsultHandler implements Converter<String, List<TeamDoctorConsultDTO>> {

    @Value("${team.doctor.consult.mapping}")
    private String mappingConfigs;

    private final ObjectMapper objectMapper;

    public TeamDoctorConsultHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public List<TeamDoctorConsultDTO> convert(String source) {
        List<TeamDoctorConsultDTO> dtoList = Collections.emptyList();
        try {
            dtoList = objectMapper.readValue(source, new TypeReference<List<TeamDoctorConsultDTO>>() {
            });
        } catch (IOException e) {
            log.error("Failed to convert value to List<TeamDoctorConsultDTO>: " + source, e);
        }
        return dtoList;
    }

    public Map<Long, TeamDoctorConsultDTO> getConsultConfig() {
        List<TeamDoctorConsultDTO> convert = this.convert(mappingConfigs);
        return convert.stream().collect(Collectors.toMap(TeamDoctorConsultDTO::getUcDoctorId, Function.identity()));
    }
}
