package com.itjiajun.ui;

import com.itjiajun.dao.ExecutionManager;
import com.itjiajun.dao.TestCaseManager;
import com.itjiajun.domain.Execution;
import com.itjiajun.service.CaseKeeperService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ExecutionDialog extends JDialog {
    private TestCaseManager testCaseManager;            //用于获取选中的用户
    private ExecutionManager executionManager;          //用于查找、修改、删除执行记录
    private CaseKeeperService caseKeeperService;
    private int id;         //接受选中用例的id

    private JTable executions;          //用于显示所有用例数据
    private DefaultTableModel tableModel;

    private JLabel statusBar;           //状态栏，显示有多少条用例

    private JButton modify;         //修改按钮，绑定修改执行记录的方法
    private JButton delete;         //删除按钮，绑定删除执行记录的方法

    public ExecutionDialog(JFrame jFrame, TestCaseManager testCaseManager, ExecutionManager executionManager,CaseKeeperService caseKeeperService,int id){
        super(jFrame,"用例执行记录界面",true);
        this.testCaseManager = testCaseManager;
        this.executionManager = executionManager;
        this.caseKeeperService = caseKeeperService;
        this.id = id;

        //设置页面大小以及出现位置
        setSize(720,450);
        setLocationRelativeTo(jFrame);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        //第一行，加功能按钮，修改和删除
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        modify = new JButton("修改");
        delete = new JButton("删除");
        row1.add(modify);
        row1.add(delete);

        modify.addActionListener(e -> updateExecution());
        delete.addActionListener(e -> deleteExecution());

        //第二行：建立表，设置列名
        String[] header = {"ID", "用例ID", "用例标题", "执行备注", "执行结果", "执行时间"};
        tableModel = new DefaultTableModel(header,0){
            public boolean isCellEditable(int row,int colume){
                return false;
            }
        };
        executions = new JTable(tableModel){
            public String getToolTipText(java.awt.event.MouseEvent e){
                int row = rowAtPoint(e.getPoint());
                int column = columnAtPoint(e.getPoint());
                if (row >= 0 && column >= 0){
                    Object value = getValueAt(row,column);
                    return value == null ? null : value.toString();
                }
                return null;
            }
        };

        ToolTipManager.sharedInstance().setInitialDelay(200);           //设置首次显示延迟为200ms，就是停留0.2s后显示
        ToolTipManager.sharedInstance().setReshowDelay(100);            //移到另一个格子上0.1s后就显示

        //表格行数无上线，需要用滚动面板包含
        JScrollPane executionScrollPane = new JScrollPane(executions);

        getContentPane().add(row1,BorderLayout.NORTH);
        getContentPane().add(executionScrollPane, BorderLayout.CENTER);

        executions.addMouseListener(new java.awt.event.MouseAdapter(){
            public void mouseClicked(java.awt.event.MouseEvent e){
                ExecutionDialog.this.showExecutionDetails(e);
            }
        });

        //状态栏
        statusBar = new JLabel("就绪...");
        statusBar.setHorizontalAlignment(JLabel.CENTER);
        getContentPane().add(statusBar,BorderLayout.SOUTH);

        //加载表格数据与状态栏内容
        showExecutions();
    }

    //在数据库中的execution表中进行查询并导出到tableModel中
    public void showExecutions(){
        tableModel.setRowCount(0);
        List<Execution> executionList = executionManager.findExecutionById(id);
        for(Execution execution : executionList){
            Object[] row = new Object[]{
                    execution.getId(),
                    execution.getCase_id(),
                    execution.getCase_title(),
                    execution.getRemark(),
                    execution.getResult(),
                    execution.getExecuted_at()
            };
            tableModel.addRow(row);
        }
        statusBar.setText("共" + executionList.size() + "条执行记录");
    }

    //修改执行记录
    public void updateExecution(){
        int lineNum = executions.getSelectedRow();
        if (lineNum == -1){
            JOptionPane.showMessageDialog(this,"请单击选中要修改的执行记录！","提示",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (int)executions.getValueAt(lineNum,0);
        ExecutionEditDialog executionEditDialog = new ExecutionEditDialog(this,executionManager,caseKeeperService,id);
        executionEditDialog.setVisible(true);
        showExecutions();
    }

    //删除执行记录
    public void deleteExecution(){
        int lineNum = executions.getSelectedRow();
        if (lineNum == -1){
            JOptionPane.showMessageDialog(this,"请单击选中要删除的执行记录！","提示",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (int)executions.getValueAt(lineNum,0);
        ExecutionDeleteDialog executionDeleteDialog = new ExecutionDeleteDialog(this,executionManager,caseKeeperService,id);
        executionDeleteDialog.setVisible(true);
        showExecutions();
    }

    private void showExecutionDetails(java.awt.event.MouseEvent e){
        if (e.getClickCount() == 2){            //双击时触发
            int row = executions.getSelectedRow();
            if (row != -1){         //点击的位置不在数据行上时不触发
                int execution_id = (int)executions.getValueAt(row,0);
                String caseTitle = (String)executions.getValueAt(row,2);
                ExecutionDetailsDialog executionDetailsDialog = new ExecutionDetailsDialog(this,executionManager,execution_id,caseTitle);
                executionDetailsDialog.setVisible(true);
                showExecutions();
            }
        }
    }
}
