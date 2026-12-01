package com.zkxproject.project_display.vo.project;

import java.util.List;

public record UpdateProjectRequest(
        Long projectId,
        String name,
        String introduce,
        Integer type,
        Integer displayForm,
        Integer projectYear,
        String projectDate,
        String myRole,
        List<String> tech,
        String projectBackground,
        String myJobPart,
        List<String> projectStar,
        String urlPc,
        String urlMobile,
        String showColor,
        String headerPageImages
) {
}
