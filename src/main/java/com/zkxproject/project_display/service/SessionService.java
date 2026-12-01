package com.zkxproject.project_display.service;


import com.zkxproject.project_display.entity.AuthSession;
import com.zkxproject.project_display.entity.InviteCode;
import com.zkxproject.project_display.exception.BusinessException;
import com.zkxproject.project_display.mapper.AuthSessionMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;



@Service
public class SessionService {

    @Autowired
    JsonMapper jsonMapper;

    @Autowired
    AuthSessionMapper sessionMapper;

    @Autowired
    StringRedisTemplate redisTemplate;

    private static final Logger log = LoggerFactory.getLogger(SessionService.class);

    private static final String KEY_PREFIX = "auth:session:";

    /*
    *   管理员账号验证通过之后，创建登录会话。
    * */

    @Transactional
    public AuthSession createAdminSession(Long adminId){
        if(adminId == null||adminId<=0){
            throw new IllegalArgumentException("管理员ID不合法");
        };
        Instant issuedAt =
                Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Instant expiresAt = issuedAt.plus(Duration.ofHours(2));
        AuthSession session = new AuthSession(
                UUID.randomUUID().toString(),
                adminId.toString(),
                "ADMIN",
                issuedAt,
                expiresAt,
                null
        );

        int rows = sessionMapper.insertSession(session);

        if(rows!=1){
            throw new BusinessException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "会话保存失败"
            );
        }
        writeCache(session);
        return session;
    }


    /*
    * 查询有效会话，首先通过redis查询
    * */
    public AuthSession getAdminSession(String sessionId){
        if(sessionId==null||sessionId.isBlank()){
            throw unauthorized();
        }

        String redisValue;
        try{
            redisValue = redisTemplate.opsForValue().get(KEY_PREFIX + sessionId);
            if(redisValue==null||redisValue.isBlank()){
                throw unauthorized();
            }
        }catch (DataAccessException e){
            log.error("读取Redis会话失败", e);
            throw unavailable();
        }

        AuthSession session;


        // 将查询到的redis中的value转成AuthSession
        try{
                session = jsonMapper.readValue(redisValue, AuthSession.class);
        }catch (JacksonException e){
            log.error("Json格式错误",e);
            throw unauthorized();
        }

        // 检查会话内容
        if(session==null||
        !sessionId.equals(session.id())||
        session.revokedAt()!=null||
        session.expiresAt()==null||
        !session.expiresAt().isAfter(Instant.now())){
            throw unauthorized();
        }
        return session;
    }


    /*
    * 主动退出或管理员注销
    * */
    public void revokeSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw unauthorized();
        }

        // Redis删除成功，才表示在线会话已经失效。
        try {
            redisTemplate.delete(KEY_PREFIX + sessionId);
        } catch (DataAccessException e) {
            log.error("删除Redis会话失败", e);
            throw unavailable();
        }

        // MySQL只记录退出历史，失败不能恢复已删除的会话。
        try {
            sessionMapper.revoke(sessionId);
        } catch (DataAccessException e) {
            log.warn("Redis会话已删除，但数据库退出记录更新失败", e);
        }
    }

    /*
    * 游客通过邀请码访问
    */
    @Transactional
    public AuthSession createVistorSession(InviteCode inviteCode){
        if(inviteCode.getCodeHash() == null||inviteCode.getCodeHash().isBlank()){
            throw new IllegalArgumentException("邀请码格式错误");
        };
        Long expiresDuration = inviteCode.getAccessDurationMinutes();
        Instant issuedAt =
                Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Instant expiresAt = issuedAt.plus(Duration.ofMinutes(expiresDuration));

        AuthSession session = new AuthSession(
                UUID.randomUUID().toString(),
                inviteCode.getCodeHash(),
                "VISITOR",
                issuedAt,
                expiresAt,
                null
        );

        int rows = sessionMapper.insertSession(session);

        if(rows!=1){
            throw new BusinessException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "会话保存失败"
            );
        }
        writeCache(session);
        return session;
    }


    // 公开的缓存写入入口
    public void writeSessionCache(AuthSession session) {
        writeCache(session);
    }
    // 把session写入redis
    private void writeCache(AuthSession session) {
        // 这个方法要求调用方已经开启MySQL事务。
        if (!TransactionSynchronizationManager.isActualTransactionActive()
                || !TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("写入登录会话时必须存在事务");
        }

        String key = KEY_PREFIX + session.id();
        String redisValue = jsonMapper.writeValueAsString(session);

        Duration remaining =
                Duration.between(Instant.now(), session.expiresAt());

        if (remaining.isNegative() || remaining.isZero()) {
            throw unauthorized();
        }

        // 必须在写Redis之前注册，写入超时也可能实际已经写成功。
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_COMMITTED) {
                            return;
                        }

                        // 回滚或提交结果不明确时，尽力删除本次会话。
                        try {
                            redisTemplate.delete(key);
                        } catch (DataAccessException e) {
                            log.error("事务未成功提交，Redis会话清理失败", e);
                        }
                    }
                }
        );

        try {
            redisTemplate.opsForValue().set(
                    key,
                    redisValue,
                    remaining
            );
        } catch (DataAccessException e) {
            log.error("写入Redis会话失败", e);
            throw unavailable();
        }
    }
    // 封装一个登录失效的异常
    private BusinessException unauthorized(){
        return new BusinessException(
                HttpStatus.UNAUTHORIZED,"登录会话失效"
        );
    }
    // 封装一个写入redis报错的异常
    private BusinessException unavailable(){
        return new BusinessException(
                HttpStatus.SERVICE_UNAVAILABLE,"会话服务暂不可用，请稍后重试"
        );
    }


}
