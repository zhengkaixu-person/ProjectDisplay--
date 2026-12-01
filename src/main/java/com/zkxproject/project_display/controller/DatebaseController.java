package com.zkxproject.project_display.controller;

import com.zkxproject.project_display.common.Result;
import com.zkxproject.project_display.exception.BusinessException;
import com.zkxproject.project_display.mapper.DatabaseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/dev")
public class DatebaseController {
    @Autowired
    DatabaseMapper databaseMapper;

    @GetMapping("/database")
    public Result<Map<String,String>> database(){
        return Result.success(Map.of(
                "database",databaseMapper.selectDatabaseName()
        ));
    }
    @GetMapping("/getBusinessError")
    public Result<Void> getBusinessError(){
        throw new BusinessException(
                HttpStatus.BAD_REQUEST,"这是一条业务异常测试"
        );
    }
}
