package com.zkxproject.project_display.controller.project;

import com.zkxproject.project_display.common.Result;
import com.zkxproject.project_display.exception.BusinessException;
import com.zkxproject.project_display.security.CurrentUser;
import com.zkxproject.project_display.service.project.ProjectService;
import com.zkxproject.project_display.vo.project.CreateProjectRequest;
import com.zkxproject.project_display.vo.project.UpdateProjectRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/project")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // 创建项目：JSON 请求体，管理员身份由 Service 校验。
    @PostMapping("/add")
    public Result<String> createProject(
            @AuthenticationPrincipal CurrentUser currentUser,
            @RequestBody CreateProjectRequest createProjectRequest
    ) {
        return Result.success(projectService.createProject(currentUser, createProjectRequest));
    }

    // 编辑项目：JSON 请求体中的 projectId 指定更新目标。
    @PostMapping("/edit")
    public Result<String> updateProject(
            @AuthenticationPrincipal CurrentUser currentUser,
            @RequestBody UpdateProjectRequest updateProjectRequest
    ) {
        return Result.success(projectService.updateProject(currentUser, updateProjectRequest));
    }

    // 分页搜索：页码从 1 开始，项目名称可选。
    @GetMapping("/getList")
    public Result<Map<String, Object>> getProject(
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "projectName", required = false) String projectName
    ) {
        if (page < 1 || pageSize < 1 || pageSize > 100) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "页码至少为1，每页条数为1—100");
        }
        return Result.success(projectService.getProject(
                pageSize, page, projectName == null ? null : projectName.trim()
        ));
    }

    // 删除项目：通过查询参数传入项目 ID。
    @DeleteMapping("/delete")
    public Result<Boolean> deleteProject(
            @AuthenticationPrincipal CurrentUser currentUser,
            @RequestParam(name = "projectId") Long projectId
    ) {
        if (projectId <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "项目ID必须为正整数");
        }
        return Result.success(projectService.deleteProject(currentUser, projectId));
    }
}
