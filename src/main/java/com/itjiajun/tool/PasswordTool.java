package com.itjiajun.tool;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

public class PasswordTool {
    //生成密码存储一人一盐的盐
    public static String createUserSalt() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    //加密密码
    public static String encrypt(String password,String salt){
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");            //获取SHA-256加密方法
            String combined = password + salt;              //将密码与盐拼在一起再加密，增强安全等级
            byte[] digest = md.digest(combined.getBytes(StandardCharsets.UTF_8));           //加密

            StringBuilder stringBuilder = new StringBuilder();
            for (byte b : digest){
                stringBuilder.append(String.format("%02x",b));
            }
            return stringBuilder.toString();            //将字节数组转换成字符串
        }
        catch (Exception e){
            throw new RuntimeException("密码加密失败：",e);
        }
    }
}
