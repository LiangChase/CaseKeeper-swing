package com.itjiajun.dao;

import com.itjiajun.domain.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserManager {
    @Select("select * from sys_user where username = #{username}")
    public User selectUserByUsername(String username);

    @Insert("Insert into sys_user(username,password,salt) values (#{username},#{password},#{salt})")
    public int createUser(@Param("username") String username, @Param("password") String password, @Param("salt") String salt);
}
