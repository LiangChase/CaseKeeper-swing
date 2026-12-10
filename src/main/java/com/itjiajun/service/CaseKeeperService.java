package com.itjiajun.service;

import com.itjiajun.dao.ExecutionManager;
import com.itjiajun.dao.TestCaseManager;
import com.itjiajun.domain.Execution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
}
