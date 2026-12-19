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
    private JButton csvBatchAdd;            //导入csv文件批量添加按钮
    private JButton update_Case;            //修改用例按钮
    private JButton find_Case;          //查找用例按钮
    private JButton showAllCase;            //展示所有用例
    private JButton sub_Case;           //减少用例按钮
    private JButton execute;            //执行按钮（人工手动执行，后选择通过或未通过，未点击时，用例状态为“未执行”）
    private JButton executeHistory;         //查看执行历史按钮

    private JTable showCases;           //用例展示表格
    private DefaultTableModel tableModel;           //表格数据模型

    private JLabel statusBar;           //状态栏，显示当前有多少个用例了

    private List<TestCase> cases;            //用于暂存查询出来的所有用例

    private Timer autoRefreshTimer;         //用于实时刷新的定时器

    private volatile boolean isRefreshing = false;         //保证每一次的查库都是完整的
    private boolean isFind = false;         //用于保证在查找时，状态栏不会乱变

    public MainFrame(){
        //基本大框架设定
        setTitle("测试用例管理工具");           //设置标题
        setSize(920,650);           //设计尺寸
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);                //设置打开位置在中间

        tools = new JToolBar("工具栏");
        add_Case = new JButton("添加用例");
        csvBatchAdd = new JButton("csv批量添加用例");
        update_Case = new JButton("更新用例");
        find_Case = new JButton("查找用例");
        showAllCase = new JButton("全部用例");
        sub_Case = new JButton("删除用例");
        execute = new JButton("执行用例");
        executeHistory = new JButton("查看执行历史");
        tools.add(add_Case);
        tools.add(csvBatchAdd);
        tools.add(update_Case);
        tools.add(find_Case);
        tools.add(showAllCase);
        tools.add(sub_Case);
        tools.add(execute);
        tools.add(executeHistory);

        getContentPane().add(tools, BorderLayout.NORTH);

        add_Case.addActionListener(e ->  add_panel());
        csvBatchAdd.addActionListener(e -> import_panel());
        update_Case.addActionListener(e -> update_panel());
        find_Case.addActionListener(e -> find_panel());
        showAllCase.addActionListener(e -> loadData());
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

        initTableRenderer();

        showCases.addMouseListener(new java.awt.event.MouseAdapter(){
            public void mouseClicked(java.awt.event.MouseEvent e){
                if (SwingUtilities.isRightMouseButton(e)){
                    MainFrame.this.markCase(e);
                }
                else{
                    MainFrame.this.showCaseDetails(e);
                }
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

        startAutoRefresh();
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

    //查找用例界面函数，绑定查找用例按钮，点击后出发CaseFindDialog用例查找界面
    private void find_panel(){
        CaseFindDialog caseFindDialog = new CaseFindDialog(this,testCaseManager);
        caseFindDialog.setVisible(true);
        //查询结束后，获取查询结果
        List<TestCase> result = caseFindDialog.getResultList();
        if (result != null){
            isFind = true;          //设置查询状态，保证状态栏不再变换
            refreshTable(result);
        }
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
        isFind = false;         //全量查询，状态栏需要实时刷新
        refreshTable(testCaseManager.findAll());
    }

    private void refreshTable(List<TestCase> list){
        //清空原始数据
        tableModel.setRowCount(0);
        //开始加载数据
        cases = list;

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
        statusBar.setText(setStatusText(cases));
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

    //此方法用于判断用例是否需要被自动标注
    private boolean shouldMarked(TestCase testCase){
        if (testCase == null){
            return false;
        }
        if (testCase.getManual_mark() != null){
            return testCase.getManual_mark() == 1;
        }
        return "未通过".equals(testCase.getStatus());
    }

    //渲染方法，定义了上色的规则，决定了上什么颜色
    private void initTableRenderer(){
        showCases.setDefaultRenderer(Object.class,new javax.swing.table.DefaultTableCellRenderer(){
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
                java.awt.Component c = super.getTableCellRendererComponent(table,value,isSelected,hasFocus,row,column);
                //重置成默认颜色，防止串色
                if (!isSelected){
                    c.setBackground(table.getBackground());
                    c.setForeground(table.getForeground());
                }
                else {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                }

                if(row >= 0 && row < cases.size()){
                    TestCase testCase = cases.get(row);

                    if (shouldMarked(testCase)){
                        if (isSelected){
                            c.setBackground(new Color(255,180,180));
                        }
                        else{
                            c.setBackground(new Color(255,225,225));
                        }
                        c.setForeground(new Color(180,0,0));
                    }
                }
                return c;
            }
        });
    }

    private void markCase(java.awt.event.MouseEvent e){
        if (SwingUtilities.isRightMouseButton(e)){
            int row = showCases.rowAtPoint(e.getPoint());           //不能使用getSelectedRow，否则处理的是选择的亮起高亮的用例，而不是鼠标本次右键点击的用例
            if (row != -1){
                showCases.setRowSelectionInterval(row,row);
                int case_id = (int) showCases.getValueAt(row,0);
                casePopupMenu(e,case_id);
            }
        }
    }

    private void casePopupMenu(java.awt.event.MouseEvent mouseEvent,int id){
        JPopupMenu jPopupMenu = new JPopupMenu();           //创建菜单容器

        JMenuItem markAbnormal = new JMenuItem("标注异常");         //标注选项
        JMenuItem cancelMark = new JMenuItem("取消标注");           //取消标注选项
        JMenuItem restoreAutomaticJudgment = new JMenuItem("恢复自动判定");           //恢复自动判断是否标注选项

        markAbnormal.addActionListener(e -> changeManualMark(id,1));
        cancelMark.addActionListener(e -> changeManualMark(id,0));
        restoreAutomaticJudgment.addActionListener(e -> changeManualMark(id,null));

        //将选项加进去
        jPopupMenu.add(markAbnormal);
        jPopupMenu.add(cancelMark);
        jPopupMenu.add(restoreAutomaticJudgment);

        //在当前鼠标右键坐标位置弹出
        jPopupMenu.show(showCases,mouseEvent.getX(),mouseEvent.getY());
    }

    private void changeManualMark(int id,Integer manualMark){
        try{
            testCaseManager.updateManualMark(id,manualMark);
            loadData();         //更新用例的需要标注情况，能够根据新的case去判断是否标记异常
        }
        catch (Exception e){
            JOptionPane.showMessageDialog(this,"更新标记失败：" + e.getMessage(),"提示",JOptionPane.WARNING_MESSAGE);
        }
    }

    private void import_panel(){
        //文件选择框
        JFileChooser jFileChooser = new JFileChooser();
        //设置文件显示过滤，只显示csv文件
        jFileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV文件","csv"));
        //弹出打开的对话框
        int result = jFileChooser.showOpenDialog(this);
        //取消时，退出
        if (result != JFileChooser.APPROVE_OPTION){
            return;
        }
        java.io.File selectedFile = jFileChooser.getSelectedFile();
        if (selectedFile == null) {
            return;
        }
        //确定时
        java.nio.file.Path path = jFileChooser.getSelectedFile().toPath();
        //开始解析，并获取解析结果
        String importResult = caseKeeperService.importCasesFromCsv(path);
        JOptionPane.showMessageDialog(this,importResult,"提示",JOptionPane.INFORMATION_MESSAGE);
        loadData();
    }

    //统计总用例中的数量，通过数，未通过数，以及未执行数
    private String setStatusText(List<TestCase> list){
        int total = list.size();
        int pass = 0, fail = 0,wait = 0;            //用于统计通过未通过以及未执行的数量，用于放到状态栏

        for (TestCase testCase : list){
            String status = testCase.getStatus();
            if ("通过".equals(status)){
                pass++;
            }
            else if ("未通过".equals(status)){
                fail++;
            }
            else {
                wait++;
            }
        }
        double rate = total == 0 ? 0 : pass * 100.0 / total;
        return String.format("共%d条 | 通过%d条 | 未通过%d条 | 未执行%d条 | 通过率%.1f%%",total,pass,fail,wait,rate);
    }

    //刷新方法
    private void refresh(){
        if (isRefreshing || isFind) {
            return;
        }
        isRefreshing = true;

        new SwingWorker<List<TestCase>,Void>(){
            protected  List<TestCase> doInBackground(){
                return testCaseManager.findAll();
            }
            protected  void done(){
                try {
                    List<TestCase> latestList = get();
                    if (!isFind){
                        statusBar.setText(setStatusText(latestList));
                    }
                }
                catch (Exception e){
                //刷新失败，不报错也不弹窗，等待下一次成功即可
                }
                finally {
                    isRefreshing = false;
                }
            }
        }.execute();
    }

    //定时器函数，负责控制什么时候刷新
    private void startAutoRefresh(){
        autoRefreshTimer = new Timer(3000,e -> refresh());
        autoRefreshTimer.start();
    }
}
