package com.itjiajun.ui;

import com.itjiajun.dao.ExecutionManager;
import com.itjiajun.dao.TestCaseManager;
import com.itjiajun.domain.TestCase;
import com.itjiajun.service.CaseKeeperService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@Component
public class MainFrame extends JFrame{
    //映入测试用例dao操作方法，给用例添加界面提供sql数据库操作通道
    @Autowired
    TestCaseManager testCaseManager;

    @Autowired
    ExecutionManager executionManager;

    @Autowired
    CaseKeeperService caseKeeperService;

    private JToolBar tools;         //工具栏
    private JButton add_Case;           //增加用例按钮
    private JButton update_Case;            //修改用例按钮
    private JButton sub_Case;           //减少用例按钮
    private JButton execute;            //执行按钮（人工手动执行，后选择通过或未通过，未点击时，用例状态为“未执行”）
    private JButton executeHistory;         //查看执行历史按钮

    private JTable showCases;           //用例展示表格
    private DefaultTableModel tableModel;           //表格数据模型

    private JLabel statusBar;           //状态栏，显示当前有多少个用例了

    public MainFrame(){
        //基本大框架设定
        setTitle("测试用例管理工具");           //设置标题
        setSize(920,650);           //设计尺寸
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);                //设置打开位置在中间

        tools = new JToolBar("工具栏");
        add_Case = new JButton("添加用例");
        update_Case = new JButton("更新用例");
        sub_Case = new JButton("删除用例");
        execute = new JButton("执行用例");
        executeHistory = new JButton("查看执行历史");
        tools.add(add_Case);
        tools.add(update_Case);
        tools.add(sub_Case);
        tools.add(execute);
        tools.add(executeHistory);

        getContentPane().add(tools, BorderLayout.NORTH);

        add_Case.addActionListener(e ->  add_panel());
        update_Case.addActionListener(e -> update_panel());
        sub_Case.addActionListener(e -> delete_panel());
        execute.addActionListener(e -> updateStatus_panel());
        executeHistory.addActionListener(e -> execution_panel());

        //定义用例表列名
        String[] columns = {"ID","用例编号","用例标题","所属模块","优先级","前置条件","操作步骤","预期结果","状态","创建时间","更新时间"};
        //设置表格内容不可能直接编辑更改，必须通过业务功能方法
        tableModel = new DefaultTableModel(columns,0){
            public boolean isCellEditable(int row,int colume){
                return false;
            }
        };
        //根据数据模型创建用例展示表格
        showCases = new JTable(tableModel){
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

        showCases.addMouseListener(new java.awt.event.MouseAdapter(){
            public void mouseClicked(java.awt.event.MouseEvent e){
                MainFrame.this.showCaseDetails(e);
            }
        });

        //表格行数无上线，需要用滚动面板包含
        JScrollPane casesScrollPane = new JScrollPane(showCases);
        getContentPane().add(casesScrollPane, BorderLayout.CENTER);


        //创建状态栏
        statusBar = new JLabel("就绪...");
        //让内容显示在水平正中间的位置
        statusBar.setHorizontalAlignment(JLabel.CENTER);
        getContentPane().add(statusBar, BorderLayout.SOUTH);
    }


    //添加用例界面函数，绑定添加用例按钮，点击后触发CaseAddDialog用例添加操作界面
    private void add_panel(){
        CaseAddDialog caseAddDialog = new CaseAddDialog(this,testCaseManager);
        caseAddDialog.setVisible(true);
        loadData();
    }

    //修改用例界面函数，绑定修改用例按钮，点击后触发CaseEditDialog用例修改操作界面
    private void update_panel(){
        int lineNum = showCases.getSelectedRow();
        if (lineNum == -1){
            JOptionPane.showMessageDialog(this,"请单击选中要修改的用例！","提示",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int case_id = (int)showCases.getValueAt(lineNum,0);
        CaseEditDialog caseEditDialog = new CaseEditDialog(this,testCaseManager,case_id);
        caseEditDialog.setVisible(true);
        loadData();
    }

    //删除用例界面函数，绑定删除用例按钮，点击后触发CaseDeleteDialog用例删除操作界面
    private void delete_panel(){
        int lineNum = showCases.getSelectedRow();
        if (lineNum == -1){
            JOptionPane.showMessageDialog(this,"请单击选中要删除的用例！","提示",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int case_id = (int)showCases.getValueAt(lineNum,0);
        CaseDeleteDialog caseDeleteDialog = new CaseDeleteDialog(this,testCaseManager,case_id);
        caseDeleteDialog.setVisible(true);
        loadData();
    }

    private void execution_panel(){
        int lineNum = showCases.getSelectedRow();
        if (lineNum == -1){
            JOptionPane.showMessageDialog(this,"请单击选中要查看的用例！","提示",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int case_id = (int)showCases.getValueAt(lineNum,0);
        ExecutionDialog executionDialog = new ExecutionDialog(this,testCaseManager,executionManager,caseKeeperService,case_id);
        executionDialog.setVisible(true);
        loadData();
    }

    private void updateStatus_panel(){
        int lineNum = showCases.getSelectedRow();
        if (lineNum == -1){
            JOptionPane.showMessageDialog(this,"请单击选中要设置执行状态的用例！","提示",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int case_id = (int)showCases.getValueAt(lineNum,0);
        CaseExecuteStatus caseExecuteStatus = new CaseExecuteStatus(this,testCaseManager,caseKeeperService,case_id);
        caseExecuteStatus.setVisible(true);
        loadData();
    }

    @PostConstruct          //不能在构造方法中直接调用loadData，spring是先加载构造方法再自动装配dao的，用此注解在自动装配完后，spring会自动调用
    //用例表格加载内容函数，将数据库中的用例展示在表格中
    public void loadData(){
        //清空原始数据
        tableModel.setRowCount(0);
        //开始加载数据
        List<TestCase> cases = testCaseManager.findAll();

        for (TestCase testCase:cases){
            Object[] rowData = new Object[]{
                    testCase.getId(),
                    testCase.getCase_no(),
                    testCase.getTitle(),
                    testCase.getModule(),
                    testCase.getPriority(),
                    testCase.getPrecondition(),
                    testCase.getSteps(),
                    testCase.getExpected(),
                    testCase.getStatus(),
                    testCase.getCreated_at(),
                    testCase.getUpdated_at()
            };
            tableModel.addRow(rowData);
        }
        statusBar.setText("共" + cases.size() + "条测试用例");
    }

    private void showCaseDetails(java.awt.event.MouseEvent e){
        if (e.getClickCount() == 2){            //双击时触发
            int row = showCases.getSelectedRow();
            if (row != -1){         //点击的位置不在数据行上时不触发
                int case_id = (int) showCases.getValueAt(row,0);
                CaseDetailsDialog caseDetailsDialog = new CaseDetailsDialog(this,testCaseManager,case_id);
                caseDetailsDialog.setVisible(true);
                loadData();
            }
        }
    }
}
