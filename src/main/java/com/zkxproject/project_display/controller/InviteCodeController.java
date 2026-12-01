package com.zkxproject.project_display.controller;

import com.zkxproject.project_display.common.Result;
import com.zkxproject.project_display.security.CurrentUser;
import com.zkxproject.project_display.service.InviteCodeService;
import com.zkxproject.project_display.vo.inviteCode.CreateInviteRequest;
import com.zkxproject.project_display.vo.inviteCode.CreateInviteResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/invite")
public class InviteCodeController {

    @Autowired
    InviteCodeService inviteCodeService;


    @PostMapping("/createInviteCode")
    public Result<CreateInviteResponse> createInviteCode(
            @AuthenticationPrincipal CurrentUser currentUser,
            @RequestBody CreateInviteRequest createInviteRequest
    ) {
        return Result.success(
                inviteCodeService.createInviteCode(
                        currentUser,
                        createInviteRequest
                )
        );
    }

    @PostMapping("/loginInviteCode")
    public Result<Map<String,String>> loginInviteCode(
            @RequestBody Map<String,String> body
    ){
        String inviteCode = body.get("inviteCode");
        String token = inviteCodeService.loginInviteCode(inviteCode);
        Map<String,String> map = new HashMap<>();
        map.put("token", token);
        return Result.success(map);
    }
}
