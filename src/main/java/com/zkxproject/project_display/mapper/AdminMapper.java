package com.zkxproject.project_display.mapper;


import com.zkxproject.project_display.entity.AdminAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AdminMapper {
    AdminAccount selectByUsername(
            @Param("username") String username
    );
}
