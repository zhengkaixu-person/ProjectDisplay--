package com.zkxproject.project_display.typehandler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.*;
import java.util.List;

public class StringListTypeHandler extends BaseTypeHandler<List<String>> {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final TypeReference<List<String>> LIST_TYPE =
            new TypeReference<List<String>>() {};

    // 写入数据库
    @Override
    public void setNonNullParameter(
            PreparedStatement ps,
            int index,
            List<String> parameter,
            JdbcType jdbcType) throws SQLException {

        try {
            ps.setString(index, MAPPER.writeValueAsString(parameter));
        } catch (JsonProcessingException e) {
            throw new SQLException("字符串列表转JSON失败", e);
        }
    }

    // 按列名读取
    @Override
    public List<String> getNullableResult(
            ResultSet rs, String columnName) throws SQLException {
        return parse(rs.getString(columnName));
    }

    // 按列序号读取
    @Override
    public List<String> getNullableResult(
            ResultSet rs, int columnIndex) throws SQLException {
        return parse(rs.getString(columnIndex));
    }

    // 读取存储过程结果
    @Override
    public List<String> getNullableResult(
            CallableStatement cs, int columnIndex) throws SQLException {
        return parse(cs.getString(columnIndex));
    }

    private List<String> parse(String json) throws SQLException {
        if (json == null) {
            return null;
        }

        try {
            return MAPPER.readValue(json, LIST_TYPE);
        } catch (JsonProcessingException e) {
            throw new SQLException("JSON转字符串列表失败", e);
        }
    }
}