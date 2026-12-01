package com.zkxproject.project_display.service;


import com.zkxproject.project_display.entity.AuthSession;
import com.zkxproject.project_display.entity.InviteCode;
import com.zkxproject.project_display.exception.BusinessException;
import com.zkxproject.project_display.mapper.InviteCodeMapper;
import com.zkxproject.project_display.security.CurrentUser;
import com.zkxproject.project_display.utils.InviteCodeUtils;
import com.zkxproject.project_display.vo.inviteCode.CreateInviteRequest;
import com.zkxproject.project_display.vo.inviteCode.CreateInviteResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class InviteCodeService {

    @Autowired
    InviteCodeMapper inviteCodeMapper;

    @Autowired
    SessionService sessionService;

    @Autowired
    JwtService jwtService;

    // 创建hash
    public CreateInviteResponse createInviteCode(
            CurrentUser currentUser,
            CreateInviteRequest createInviteRequest
    ){
        if(currentUser == null) {
            throw new BusinessException(
                    HttpStatus.UNAUTHORIZED,"请先登录"
            );
        }
        String role = currentUser.role();
        if(role == null ||role.isBlank()) {
            throw new BusinessException(
                    HttpStatus.UNAUTHORIZED,"登录无效，请重新登录"
            );
        }
        if(!"ADMIN".equals(role)) {
            throw new BusinessException(
                    HttpStatus.FORBIDDEN,"暂无权限"
            );
        }
        if(createInviteRequest.duration() <=0 || createInviteRequest.days() <=0){
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,"访问时长和可兑换时间不可以为空"
            );
        }
        String remark = createInviteRequest.remark();
        String inviteCode = UUID.randomUUID().toString();
        String inviteHashCode = InviteCodeUtils.hash(inviteCode);
        Instant redeemExpireAt = Instant.now().plus(Duration.ofDays(createInviteRequest.days()));

        InviteCode inviteCodeEntity = new InviteCode();
        inviteCodeEntity.setRemark(remark);
        inviteCodeEntity.setAccessDurationMinutes(createInviteRequest.duration());
        inviteCodeEntity.setCodeHash(inviteHashCode);
        inviteCodeEntity.setRedeemExpireAt(
                Timestamp.from(redeemExpireAt)
        );
        int nums = inviteCodeMapper.insertInviteCode(inviteCodeEntity);
        if(nums < 1) {
            throw new BusinessException(
                    HttpStatus.INTERNAL_SERVER_ERROR,"生成邀请码失败"
            );
        }
        return new CreateInviteResponse(inviteCode);
    }

    @Transactional
    public String loginInviteCode(String inviteCode) {
        if (inviteCode == null || inviteCode.isBlank()) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "邀请码不能为空"
            );
        }

        String inviteHashCode = InviteCodeUtils.hash(inviteCode);

        InviteCode inviteCodeEntity =
                inviteCodeMapper.getInviteCode(inviteHashCode);

        if (inviteCodeEntity == null
                || !Integer.valueOf(1).equals(inviteCodeEntity.getStatus())) {
            throw new BusinessException(
                    HttpStatus.UNAUTHORIZED,
                    "邀请码已使用或不可用"
            );
        }

        Timestamp redeem = inviteCodeEntity.getRedeemExpireAt();

        if (redeem == null
                || !redeem.toInstant().isAfter(Instant.now())) {
            throw new BusinessException(
                    HttpStatus.UNAUTHORIZED,
                    "邀请码已过期或不可用"
            );
        }

        // 这里只创建会话并写MySQL，不写Redis。
        AuthSession session =
                sessionService.createVistorSession(inviteCodeEntity);

        inviteCodeEntity.setUsedAt(
                Timestamp.from(session.issuedAt())
        );
        inviteCodeEntity.setSessionId(session.id());
        inviteCodeEntity.setStatus(2);

        int rows = inviteCodeMapper.updateInviteCode(inviteCodeEntity);

        if (rows != 1) {
            throw new BusinessException(
                    HttpStatus.UNAUTHORIZED,
                    "邀请码已使用、过期或不可用"
            );
        }

        String token = jwtService.createToken(
                session.subjectId(),
                session.id(),
                session.role(),
                session.issuedAt(),
                session.expiresAt()
        );

        // 所有SQL执行完成后，再写Redis。
        sessionService.writeSessionCache(session);

        return token;
    }
}
