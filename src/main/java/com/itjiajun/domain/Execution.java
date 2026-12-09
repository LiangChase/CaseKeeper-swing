package com.itjiajun.domain;

import java.time.LocalDateTime;

public class Execution {
    private int id;         //数据库内部标识
    private int case_id;            //对应数据库里面的用例id
    private String case_title;          //对应数据库里的用例的title
    private String result;          //执行结果
    private String remark;          //执行备注
    private LocalDateTime executed_at;          //执行时间

    public Execution(){}

    public Execution(LocalDateTime executed_at, String remark, String result, int case_id) {
        this.executed_at = executed_at;
        this.remark = remark;
        this.result = result;
        this.case_id = case_id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCase_id() {
        return case_id;
    }

    public void setCase_id(int case_id) {
        this.case_id = case_id;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getExecuted_at() {
        return executed_at;
    }

    public void setExecuted_at(LocalDateTime executed_at) {
        this.executed_at = executed_at;
    }

    public String getCase_title() {
        return case_title;
    }

    public void setCase_title(String case_title) {
        this.case_title = case_title;
    }
}
