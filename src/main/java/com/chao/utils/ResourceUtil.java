package com.chao.utils;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.ClassPathResource;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * @author 超chao
 * @version 1.0
 * @date 2026/4/1 13:11
 * @description
 */
public class ResourceUtil {
    private static final int BUFFER_SIZE = 1024 * 4;

    /**
     * 从资源文件写出流
     *
     * @param response
     * @param path
     * @throws Exception
     */
    public static void write(HttpServletResponse response, String path) throws Exception {

        // 获取文件读成流
        InputStream fis = new ClassPathResource(path).getInputStream();
        byte[] data = toByteArray(fis);

        // 设置响应头
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");

        // 输出流文件
        OutputStream os = new BufferedOutputStream(response.getOutputStream());
        os.write(data);
        os.flush();
        os.close();
    }


    /**
     * 数据流转换btye[]
     *
     * @param input
     * @return
     * @throws IOException
     */
    public static byte[] toByteArray(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[BUFFER_SIZE];
        int n = 0;
        while (-1 != (n = input.read(buffer))) {
            output.write(buffer, 0, n);
        }
        return output.toByteArray();
    }
}
