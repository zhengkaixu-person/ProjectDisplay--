package com.zkxproject.project_display.mapper;


import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DatabaseMapper {
    String selectDatabaseName();
}
