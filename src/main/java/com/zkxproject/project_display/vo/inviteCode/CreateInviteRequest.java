package com.zkxproject.project_display.vo.inviteCode;

public record CreateInviteRequest(
        int duration,
        String remark,
        int days
) {
}
