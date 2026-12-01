package com.zkxproject.project_display.vo.project;

import java.util.List;

public record ProjectListResponse<T>(
        long total,
        int page,
        int pageSize,
        List<T> list
) {
}
