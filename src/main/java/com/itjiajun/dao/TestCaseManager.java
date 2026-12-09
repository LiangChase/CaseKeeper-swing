package com.itjiajun.dao;

import com.itjiajun.domain.Test_Case;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TestCaseManager {
    @Select("select * from test_case")
    public List<Test_Case> findAll();

    @Select("select * from test_case where case_no = #{case_no}")
    public Test_Case findCaseByCaseNo(String case_no);

    @Select("select * from test_case where title LIKE CONCAT('%',#{title},'%')")
    public List<Test_Case> findCaseByTitle(String title);

    @Select("select * from test_case where priority = #{priority}")
    public List<Test_Case> findCaseByPriority(String priority);

    @Select("select * from test_case where status = #{status}")
    public List<Test_Case> findCaseByStatus(String status);

    @Select("select * from test_case where module = #{module}")
    public List<Test_Case> findCaseByModule(String module);

    @Insert("insert into test_case(case_no,title,module,priority,precondition,steps,expected,status) values" +
            "(#{case_no},#{title},#{module},#{priority},#{precondition},#{steps},#{expected},#{status})")
    public int addCase(@Param("case_no")String case_no,@Param("title")String title,@Param("module")String module,@Param("priority")String priority,@Param("precondition")String precondition,@Param("steps")String steps,@Param("expected")String expected,@Param("status")String status);

    @Update("update test_case set " +
            "case_no = IFNULL(#{case_no},case_no)," +
            "title = IFNULL(#{title},title)," +
            "module = IFNULL(#{module},module)," +
            "priority = IFNULL(#{priority},priority)," +
            "precondition = IFNULL(#{precondition},precondition)," +
            "steps = IFNULL(#{steps},steps)," +
            "expected = IFNULL(#{expected},expected) " +
            "where id = #{id}")
    public int updateCase(@Param("id")int id,@Param("case_no")String case_no,@Param("title")String title,@Param("module")String module,@Param("priority")String priority,@Param("precondition")String precondition,@Param("steps")String steps,@Param("expected")String expected);

    @Delete("delete from test_case where id = #{id}")
    public int deleteCaseById(int id);

    @Delete("delete from test_case where case_no = #{case_no}")
    public int deleteCaseByCaseNo(String case_no);

    @Delete("delete from test_case where title = #{title}")
    public int deleteCaseByTitle(String title);


}
