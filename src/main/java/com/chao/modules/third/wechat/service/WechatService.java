package com.chao.modules.third.wechat.service;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.chao.api.api.ApiError;
import com.chao.api.exception.ServiceException;
import com.chao.modules.third.wechat.dto.WeChatTokenDTO;
import com.chao.utils.http.HttpClientUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author 超chao
 * @Description
 * @Date 2026/1/8 周四 13:05
 * @Version 1.0
 */
@Log4j2
@Component
public class WechatService {
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public WechatService() {
        this.restTemplate = createRestTemplate();
        this.objectMapper = new ObjectMapper();
    }



    @Value("${wechat.wmp.appId}")
    private String appId;
    @Value("${wechat.wmp.appSecret}")
    private String appSecret;
    @Value("${wechat.wmp.qrCodeEnvVersion}")
    private String qrCodeEnvVersion;
    /**
     * 获取微信AccessToken
     */
    private static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid={appId}&secret={appSecret}";

    /**
     * 获取微信sessionKey和openid
     */
    private static final String SESSION_KEY_URL = "https://api.weixin.qq.com/sns/jscode2session?appid={appId}&secret={appSecret}&js_code={code}&grant_type=authorization_code";

    /**
     * 获取小程序码
     */
    private static final String QR_CODE_URL = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token={accessToken}";

    private RestTemplate createRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        for (HttpMessageConverter<?> converter : restTemplate.getMessageConverters()) {
            if (converter instanceof MappingJackson2HttpMessageConverter jacksonConverter) {
                List<MediaType> mediaTypes = new ArrayList<>(jacksonConverter.getSupportedMediaTypes());
                if (!mediaTypes.contains(MediaType.TEXT_PLAIN)) {
                    mediaTypes.add(MediaType.TEXT_PLAIN);
                }
                jacksonConverter.setSupportedMediaTypes(mediaTypes);
            }
        }
        return restTemplate;
    }

    /**
     * 获取accessToken
     *
     * @return
     */
    public String requestAccess() {
        try {
            // 构建完整请求URL
            String requestUrl = ACCESS_TOKEN_URL.replace("{appId}", appId)
                    .replace("{appSecret}", appSecret);

            // 获得返回JSON
            String json = HttpClientUtil.getJson(requestUrl, null, null);

            JSONObject jsonObject = JSON.parseObject(json);
            String accessToken = jsonObject.getString("access_token");
            if (StrUtil.isBlank(accessToken)) {
                log.error("accessToken为空！");
            }

            return accessToken;
        } catch (Exception e) {
            log.error("获取微信accessToken失败！", e);
            throw new ServiceException(ApiError.ERROR_10070002);
        }
    }

    /**
     * 生成小程序码（无数量限制）
     *
     * @param params  路径，示例：id:123&scanAgentId:456 或 id:123
     * @param width 宽度，默认280
     * @param page  页面，默认pages/product-detail/product-detail、
     * @return 小程序码字节数组 Base64编码 小程序回显示该二维码
     */
    public byte[] generateUnlimitedQRCode(String params, int width, String page) {
        try {
            String accessToken = requestAccess();

            Map<String, Object> requestBody = getStringObjectMap(params, width, page,qrCodeEnvVersion);

            String payload;
            payload = objectMapper.writeValueAsString(requestBody);

            RequestEntity<String> request = RequestEntity
                    .post(URI.create(QR_CODE_URL.replace("{accessToken}", accessToken)))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload);

            log.info("调用微信小程序码接口，请求URL={}, headers={}, body={}",
                    QR_CODE_URL, request.getHeaders(), request.getBody());

            ResponseEntity<byte[]> response = restTemplate.exchange(
                    request,
                    byte[].class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // 检查是否是错误响应（微信API错误时返回JSON）
                String bodyStr = new String(response.getBody());
                if (bodyStr.startsWith("{")) {
                    log.error("生成小程序码失败: {}", bodyStr);
                    throw new ServiceException(ApiError.ERROR_10070001);
                }
                return response.getBody();
            } else {
                log.error("HTTP请求生成小程序码失败: {}", response.getStatusCode());
                throw new ServiceException(ApiError.ERROR_10070001);
            }
        } catch (ServiceException e){
            throw e;
        } catch (Exception e) {
            log.error("生成小程序码失败", e);
            throw new ServiceException(ApiError.ERROR_10070001);
        }
    }

    private static Map<String, Object> getStringObjectMap(String params, int width, String page, String qrCodeEnvVersion) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("scene", params);
        requestBody.put("page", page);
        requestBody.put("width", width);
        requestBody.put("auto_color", false);
        requestBody.put("check_path", false);
        requestBody.put("env_version", qrCodeEnvVersion);//小程序码记得切换为release 正式版
        Map<String, Integer> lineColor = new HashMap<>();
        lineColor.put("r", 0);
        lineColor.put("g", 0);
        lineColor.put("b", 0);
        requestBody.put("line_color", lineColor);
        return requestBody;
    }

    /**
     * 通过微信code获得用户信息
     *
     * @param code 微信code
     * @return 微信用户信息
     */
    public WeChatTokenDTO requestLogin(String code) {

        try {
            // 构建完整请求URL
            String requestUrl = SESSION_KEY_URL.replace("{appId}", appId)
                    .replace("{appSecret}", appSecret)
                    .replace("{code}", code);

            // 获得返回JSON
            String json = HttpClientUtil.getJson(requestUrl, null, null);

            // 转换为登录结果
            WeChatTokenDTO rest = JSON.parseObject(json, WeChatTokenDTO.class);

            return rest;
        } catch (Exception e) {
            log.error("获取微信accessToken失败，code {}", code);
            throw new ServiceException(ApiError.ERROR_10070003);
        }
    }
}
