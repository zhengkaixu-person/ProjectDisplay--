package com.zkxproject.project_display.mapper;

import com.zkxproject.project_display.entity.InviteCode;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InviteCodeMapper {

    InviteCode getInviteCode(String inviteCode);

    int insertInviteCode(InviteCode inviteCode);

    int updateInviteCode(InviteCode inviteCode);

    int deleteInviteCode(String inviteCode);
}
