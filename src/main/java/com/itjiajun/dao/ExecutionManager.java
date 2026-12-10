package com.itjiajun.dao;

import com.itjiajun.domain.Execution;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ExecutionManager {
    @Select("select e.id,e.case_id,t.title as case_title,e.result,e.remark,e.executed_at from execution e " +
            "left join test_case t on e.case_id = t.id")
    public List<Execution> findAll();

    @Select("select e.id,e.case_id,t.title as case_title,e.result,e.remark,e.executed_at from execution e " +
            "left join test_case t on e.case_id = t.id where case_id = #{id}")
    public List<Execution> findExecutionById(int id);

    @Select("select e.id,e.case_id,t.title as case_title,e.result,e.remark,e.executed_at from execution e " +
            "left join test_case t on e.case_id = t.id where e.id = #{id}")
    public Execution findExecutionByExecutionId(int id);

    @Select("select id from execution where case_id = #{caseId} order by id desc limit 1")
    public Integer findLatestExecutionId(@Param("caseId")Integer caseId);

    @Insert("insert into execution (case_id,result,remark) values(#{case_id},#{result},#{remark})")
    public int addExecution(@Param("case_id") int case_id,@Param("result") String result,@Param("remark") String remark);

    @Update("update execution set " +
            "result = IFNULL(#{result},result)," +
            "remark = IFNULL(#{remark},remark) " +
            "where id = #{id}")
    public int updateExecution(@Param("id") int id,@Param("result") String result,@Param("remark") String remark);

    @Delete("delete from execution where id = #{id}")
    public int delete(int id);
}
