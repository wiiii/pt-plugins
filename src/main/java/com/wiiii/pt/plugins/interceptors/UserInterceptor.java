package com.wiiii.pt.plugins.interceptors;

import cn.hutool.json.JSONUtil;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.service.bank.impl.UsersServiceImpl;
import com.wiiii.pt.plugins.utils.MD5Util;
import com.wiiii.pt.plugins.utils.UserContext;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserInterceptor implements HandlerInterceptor {

    private final UsersServiceImpl usersService;

    @Value("${nexusphp.version:1.9}")
    private String nexusphpVersion;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        // 获取 Cookies
        log.info("UserInterceptor preHandle");
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            String cSecureUid = null;
            String cSecurePass = null;
            for (Cookie cookie : cookies) {
                if ("c_secure_uid".equals(cookie.getName())) {
                    cSecureUid = cookie.getValue();
                } else if ("c_secure_pass".equals(cookie.getName())) {
                    cSecurePass = cookie.getValue();
                }
            }

            // 校验用户信息 nexusphp1.9版本校验规则不一样。
            if ("1.9".equals(nexusphpVersion)) {
                return validateUser19(cSecurePass);
            } else if ("1.8".equals(nexusphpVersion)) {
                return validateUser(cSecureUid, cSecurePass);
            }
        }

        // 用户信息无效，拒绝访问
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized"); // 返回 401 状态
        return false;
    }

    public boolean validateUser19(String cSecurePass) {
        log.info("cSecurePass:{}", cSecurePass);
        if (cSecurePass == null) {
            return false;
        }
        try {
            // URL 解码
            String decodedPass = URLDecoder.decode(cSecurePass, StandardCharsets.UTF_8);

            // Base64 解码 uid
            String base64Pass = new String(Base64.getDecoder().decode(decodedPass));
            if (!StringUtils.hasText(base64Pass)) {
                return false;
            }
            String[] split = base64Pass.split("\\.");
            String tokenJson = split[0];
            String key = split[1];

            Map<String, Object> parse = (Map<String, Object>) JSONUtil.parse(tokenJson);
            String user_id = parse.get("user_id").toString();

            // 假设这里的用户校验逻辑
            int userId = Integer.parseInt(user_id);
            if (userId <= 0) {
                return false;
            }
            Users userInfo = usersService.lambdaQuery().eq(Users::getId, userId)
                    .select(Users::getId, Users::getUsername, Users::getAuthKey).one();
            if (ObjectUtils.isEmpty(userInfo)) {
                log.info("根据Id未找到用户:{}", userId);
                return false;
            }
            String authKey = userInfo.getAuthKey();
            String expectedSignature = MD5Util.calculateHmacSHA256(tokenJson, authKey);
            if (!expectedSignature.equals(key)) {
                log.info("用户名或密码错误userId:{}", userId);
                return false;
            }
            log.info("将用户放到当前线程中userId:{}", userId);
            UserContext.set(userInfo);
            return true;
        } catch (Exception e) {
            log.info("异常：{}", e.getMessage());
            return false;
        }
    }



    private boolean validateUser(String cSecureUid, String cSecurePass) {
        log.info("cSecureUid:{}, cSecurePass:{}", cSecureUid, cSecurePass);
        if (cSecureUid == null || cSecurePass == null) {
            return false;
        }
        try {
            // URL 解码
            String decodedUid = URLDecoder.decode(cSecureUid, StandardCharsets.UTF_8);
            String decodedPass = cSecurePass; // c_secure_pass 不需要 Base64 解码

            // Base64 解码 uid
            String base64Uid = new String(Base64.getDecoder().decode(decodedUid));

            // 假设这里的用户校验逻辑
            int userId = Integer.parseInt(base64Uid);
            if (userId <= 0) {
                return false;
            }
            Users userInfo = usersService.lambdaQuery().eq(Users::getId, userId)
                    .select(Users::getId, Users::getUsername, Users::getPasshash).one();
            if (ObjectUtils.isEmpty(userInfo)) {
                log.info("根据Id未找到用户:{}", userId);
                return false;
            }
            String passhash = userInfo.getPasshash();
            String md5 = MD5Util.md5(passhash);
            if (!decodedPass.equals(md5)) {
                log.info("用户名或密码错误userId:{}", userId);
                return false;
            }
            log.info("将用户放到当前线程中userId:{}", userId);
            UserContext.set(userInfo);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清理 ThreadLocal 中的信息
        Users users = UserContext.get();
        UserContext.clear();
        log.info("UserInterceptor afterCompletion:{}", JSONUtil.toJsonStr(users));
    }


    /**
     * 验证c_secure_pass的签名是否有效
     * @param authKey 从数据库查询到的auth_key（与user_id关联）
     * @return 签名验证是否通过
     */
    public static boolean validateSignature(String tokenJson, String authKey) {
        try {
            // 1. 分割tokenJson和signature（以"."为分隔符）
            String receivedSignature = "2e6481cb3bbfb87ac8f5dc5a8519a697fb768aa63353cd85331a83f6d0df1e2c"; // 接收到的签名（Base64解码后的十六进制字符串）

            System.out.println("解析出的tokenJson: " + tokenJson);

            // 3. 使用HMAC-SHA256算法计算预期签名
            String expectedSignature = calculateHmacSHA256(tokenJson, authKey);
            System.out.println("预期签名: " + expectedSignature);

            // 4. 比对签名（忽略大小写，因为十六进制大小写不影响）
            return expectedSignature.equalsIgnoreCase(receivedSignature);

        } catch (Exception e) {
            System.out.println("签名验证失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 使用HMAC-SHA256算法计算签名
     * @param data 要签名的数据（原始tokenJson字符串）
     * @param key 密钥（auth_key）
     * @return 十六进制格式的签名
     */
    private static String calculateHmacSHA256(String data, String key){
        try {
            // 初始化HMAC-SHA256算法
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);

            // 计算签名并转换为十六进制字符串
            byte[] signatureBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            // 使用Java 17+的HexFormat转换（若使用低版本，可替换为Apache Commons Codec等工具）
            return HexFormat.of().formatHex(signatureBytes);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 测试示例
    public static void main(String[] args) {
        // 示例数据（对应你提供的案例）
        String securePassCookie = "{\"user_id\":\"10002\",\"expires\":1789307026}";
        String authKey = "0854bb078561d6df258003efec7256cfeebefd92f51df30b451a119905856408"; // 需替换为实际查询到的auth_key

        boolean isValid = validateSignature(securePassCookie, authKey);
        System.out.println("签名验证结果: " + (isValid ? "通过" : "不通过"));

    }
}
