package com.zkxproject.project_display.mapper.project;

import com.zkxproject.project_display.entity.Project;
import com.zkxproject.project_display.vo.project.CreateProjectRequest;
import com.zkxproject.project_display.vo.project.UpdateProjectRequest;
import io.jsonwebtoken.security.PublicJwkBuilder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProjectMapper {
    int insertProject(
            CreateProjectRequest createProjectRequest
    );

    List<Project> selectPageByName(
            @Param("name") String name,
            @Param("offset") long offset,
            @Param("pageSize") long pageSize
    );

    long countByName(@Param("name") String name);

    int deleteById( @Param("id") Long id);

    int updateById(
            UpdateProjectRequest updateProjectRequest
    );

}
