package com.itjiajun.dao;

import com.itjiajun.domain.TestCase;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TestCaseManager {
    @Select("select * from test_case")
    public List<TestCase> findAll();

    @Select("select * from test_case where id = #{id}")
    public TestCase findCaseById(int id);

    @Select("select * from test_case where case_no = #{case_no}")
    public TestCase findCaseByCaseNo(String case_no);

    @Select("select * from test_case where case_no like concat('%',#{keyword},'%')")
    public List<TestCase> fuzzySearchByCaseNo(String keyword);

    @Select("select * from test_case where title like concat('%',#{keyword},'%')")
    public List<TestCase> fuzzySearchByTitle(String keyword);

    @Select("select * from test_case where case_no like concat('%',#{caseNo_keyword},'%') and title like concat('%',#{title_keyword},'%')")
    public List<TestCase> fuzzySearchByCaseNoAndTitle(@Param("caseNo_keyword")String caseNo_keyword,@Param("title_keyword")String title_keyword);

    @Select("select * from test_case where title LIKE CONCAT('%',#{title},'%')")
    public List<TestCase> findCaseByTitle(String title);

    @Select("select * from test_case where priority = #{priority}")
    public List<TestCase> findCaseByPriority(String priority);

    @Select("select * from test_case where status = #{status}")
    public List<TestCase> findCaseByStatus(String status);

    @Select("select * from test_case where module = #{module}")
    public List<TestCase> findCaseByModule(String module);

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
            "expected = IFNULL(#{expected},expected)," +
            "status = IFNULL(#{status},status) " +
            "where id = #{id}")
    public int updateCase(@Param("id")int id,@Param("case_no")String case_no,@Param("title")String title,@Param("module")String module,@Param("priority")String priority,@Param("precondition")String precondition,@Param("steps")String steps,@Param("expected")String expected,@Param("status")String Status);

    @Update("UPDATE test_case set status = IFNULL(#{status},status) where id = #{id}")
    public int updateCaseStatus(@Param("id")int id,@Param("status")String status);

    @Update("update test_case set manual_mark = #{mark,jdbcType=INTEGER} where id = #{id}")
    public int updateManualMark(@Param("id") int id,@Param("mark") Integer mark);

    @Delete("delete from test_case where id = #{id}")
    public int deleteCaseById(int id);

    @Delete("delete from test_case where case_no = #{case_no}")
    public int deleteCaseByCaseNo(String case_no);

    @Delete("delete from test_case where title = #{title}")
    public int deleteCaseByTitle(String title);
}
