package com.itjiajun.service;

import com.itjiajun.dao.ExecutionManager;
import com.itjiajun.dao.TestCaseManager;
import com.itjiajun.domain.Execution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Component
public class CaseKeeperService {
    @Autowired
    TestCaseManager testCaseManager;
    @Autowired
    ExecutionManager executionManager;

    @Transactional
    public void executeCase(int id,String status,String execution_remark){
        testCaseManager.updateCaseStatus(id, status);
        executionManager.addExecution(id,status,execution_remark);
    }

    @Transactional
    public void modifyExecutionResult(Execution execution, int id, String result, String remark){
        executionManager.updateExecution(id, result, remark);
        Integer latestId = executionManager.findLatestExecutionId(execution.getCase_id());
        if (latestId == null){
            return;
        }
        if (latestId == id){
            testCaseManager.updateCaseStatus(execution.getCase_id(),result);
        }
    }

    @Transactional
    public void deleteExecution(Execution execution){
        int executionId = execution.getId();
        int caseId = execution.getCase_id();
        Integer oldLatestId = executionManager.findLatestExecutionId(caseId);
        executionManager.delete(executionId);
        Integer newLatestId = executionManager.findLatestExecutionId(caseId);
        if (newLatestId == null){
            testCaseManager.updateCaseStatus(caseId,"未执行");
            return;
        }
        if (!oldLatestId.equals(newLatestId)){
            Execution latestExecution = executionManager.findExecutionByExecutionId(newLatestId);
            testCaseManager.updateCaseStatus(latestExecution.getCase_id(),latestExecution.getResult());
        }
    }

    public String importCasesFromCsv(java.nio.file.Path csvPath){
        int success = 0;            //成功导入的行数
        int fail = 0;           //失败导入的行数
        java.util.List<String> errorLines = new java.util.ArrayList<>();

        try (java.io.BufferedReader reader = java.nio.file.Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)){
            String header = reader.readLine();

            String line;
            int lineNumber = 1;         //表头是第一行

            while ((line = reader.readLine()) != null){
                lineNumber++;

                //当前行为空时，跳过
                if (line.trim().isEmpty()){
                    continue;
                }
                //将每一行的用例通过','把每一列的数据分开
                String[] parts = line.split(",",-1);
                //检验列数，如果列数不达标，意味着缺少信息，则不符合要求，转换失败
                if (parts.length < 8){
                    fail++;
                    errorLines.add("第" + lineNumber + "行：列数不足");
                    continue;
                }
                //取出各列
                String caseNo = parts[0].trim();
                String title = parts[1].trim();
                String module = parts[2].trim();
                String priority = parts[3].trim();
                String precondition = parts[4].trim();
                String steps = parts[5].trim();
                String expect = parts[6].trim();
                String status = parts[7].trim();
                if (status.isEmpty()){
                    status = "未执行";
                }
                if (!"未执行".equals(status) && !"通过".equals(status) && !"未通过".equals(status)){
                    fail++;
                    errorLines.add("第" + lineNumber + "行：用例状态填写不符合规范");
                    continue;
                }

                //检验必填项用例编号和用例标题有没有填写，分别在parts的第一个和第二个
                if (caseNo.isEmpty() || title.isEmpty()){
                    fail++;
                    errorLines.add("第" + lineNumber + "行：缺少必填项");
                    continue;
                }
                //进行查重，caseNo不能重复
                if (testCaseManager.findCaseByCaseNo(caseNo) != null){
                    fail++;
                    errorLines.add("第" + lineNumber + "行：用例编号已存在，不可重复");
                    continue;
                }
                //检验全通过，开始加入
                try {
                    testCaseManager.addCase(caseNo, title, module, priority, precondition, steps, expect,status);
                    success++;
                }catch (Exception e){
                    fail++;
                    errorLines.add("第" + lineNumber + "行：" + e.getMessage());
                }
            }
        }
        catch (Exception e){
            return "导入异常" + e.getMessage();
        }
        String errorMsg = errorLines.isEmpty() ? "" : "\n" + String.join("\n",errorLines);
        return "导入完成，成功导入用例数：" + success + ",解析失败行数：" + fail + errorMsg;
    }
}
