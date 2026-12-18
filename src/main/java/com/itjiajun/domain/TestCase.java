package com.itjiajun.domain;

import java.time.LocalDateTime;

public class TestCase {
    private int id;               //数据库内部标识
    private String case_no;              //用例编号
    private String title;           //用例标题
    private String module;          //所属模块
    private String priority;            //优先级：高/中/低
    private String precondition;            //前置条件：如需要已登录
    private String steps;           //操作步骤
    private String expected;            //预期结果
    private String status;          //用例状态
    private LocalDateTime created_at;           //创建时间
    private LocalDateTime updated_at;            //更新时间
    private Integer manual_mark;            //标记是自动标注异常还是手动判断异常（异常-->表格标红显示）

    public TestCase(){}

    public TestCase(String case_no, String title, String module, String priority, String precondition, String steps, String expected) {
        this.case_no = case_no;
        this.title = title;
        this.module = module;
        this.priority = priority;
        this.precondition = precondition;
        this.steps = steps;
        this.expected = expected;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCase_no() {
        return case_no;
    }

    public void setCase_no(String case_no) {
        this.case_no = case_no;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getPrecondition() {
        return precondition;
    }

    public void setPrecondition(String precondition) {
        this.precondition = precondition;
    }

    public String getSteps() {
        return steps;
    }

    public void setSteps(String steps) {
        this.steps = steps;
    }

    public String getExpected() {
        return expected;
    }

    public void setExpected(String expected) {
        this.expected = expected;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public void setCreated_at(LocalDateTime created_at) {
        this.created_at = created_at;
    }

    public LocalDateTime getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(LocalDateTime updated_at) {
        this.updated_at = updated_at;
    }

    public Integer getManual_mark() {
        return manual_mark;
    }

    public void setManual_mark(Integer manual_mark) {
        this.manual_mark = manual_mark;
    }
}
