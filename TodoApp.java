import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

public class TodoApp extends JFrame {
    private DefaultListModel<String> ListModel;
    private JList<String> taskList;
    private JTextField taskInput;
    private JComboBox<String> priorityCombo;
    private JTextField deadLineInput;
    private JComboBox<String> filterCombo;
    private List<Task> taskData;
    private  JLabel countLabel;

    

    public TodoApp() {
        taskData = new ArrayList<>();


        setTitle("Todo リスト");
        setSize(800, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        ListModel = new DefaultListModel<>();
        taskList = new JList<>(ListModel);

        taskList.setCellRenderer((list, v, i, s, f) -> {
        JLabel l = new JLabel(v);
        l.setOpaque(true);
        l.setBorder(BorderFactory.createMatteBorder(0,0,1,0,Color.LIGHT_GRAY));
        l.setBackground(s ? new Color(173,216,230) : Color.WHITE);
        return l;
        });
        
        taskList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {

                    int index = taskList.locationToIndex(e.getPoint());
                    Task clickedTask = getTaskAtFilteredIndex(index);
                    if (clickedTask != null) {
                        clickedTask.setCompleted(!clickedTask.isCompleted());
                        refreshList();

                    }
                }
            }
        });
        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(100, 149, 237), 2));
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createBottomPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

        controlPanel.add(new JLabel("フィルター:"));
        filterCombo = new JComboBox<>(new String[] { "すべて", "完了", "未完了" });

        filterCombo.addActionListener(e -> filterTasks());
        controlPanel.add(filterCombo);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(controlPanel, BorderLayout.WEST);
        countLabel = new JLabel("合計:0 | 完了:0 | 未完了:0");
        countLabel.setBorder(new EmptyBorder(0,20,0,0));
        topPanel.add(countLabel, BorderLayout.EAST);
        updateCountLabel();
        mainPanel.add(topPanel, BorderLayout.NORTH);


        JPanel inputPanel = new JPanel(new GridLayout(2, 1, 5, 15));
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        row1.add(new JLabel("タスク:"));
        taskInput = new JTextField(15);
        row1.add(taskInput);

        row1.add(new JLabel("優先度:"));
        priorityCombo = new JComboBox<>(new String[] { "高", "中", "低" });
        priorityCombo.setSelectedIndex(1);
        row1.add(priorityCombo);

        inputPanel.add(row1);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));

        row2.add(new JLabel("期限 (YY-MM-DD):"));
        deadLineInput = new JTextField(10);
        row2.add(deadLineInput);

        JButton addButton = new JButton("追加");
        addButton.addActionListener(e -> addTask());
        row2.add(addButton);

        JButton deleteButton = new JButton("削除");
        deleteButton.addActionListener(e -> deleteTask());
        row2.add(deleteButton);

        inputPanel.add(row2);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        return mainPanel;
    }

    private void addTask() {
        String text = taskInput.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "タスク内容を入力してください。", "入力エラー", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String priority = (String) priorityCombo.getSelectedItem();
        String deadline = deadLineInput.getText().trim();

        Task newTask = new Task(text, priority, deadline);
        taskData.add(newTask);

        refreshList();

        taskInput.setText("");
        deadLineInput.setText("");
    }

    private void deleteTask() {

        int selectedIndex = taskList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "削除するタスクを選択してください。", "選択エラー", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Task taskToDelete = getTaskAtFilteredIndex(selectedIndex);
        if (taskToDelete != null) {
            taskData.remove(taskToDelete);
            refreshList(); 
        }
    }

    private void filterTasks() {
        refreshList();
    }

    private void refreshList() {
        ListModel.clear();
        String filterType = (String) filterCombo.getSelectedItem();
        for (Task task : taskData) {
            if (filterType.equals("完了") && !task.isCompleted())
                continue;
            if (filterType.equals("未完了") && task.isCompleted())
                continue;

            String checkbox = task.isCompleted() ? "☑️" : "⬜";
            String deadlineText = task.getDeadline().isEmpty() ? "" : "📅 " + task.getDeadline();

            String displayText = checkbox + " " + " [" + task.getPriority() + "] " + task.getText() + " "
                    + deadlineText;

            ListModel.addElement(displayText);
        }
        updateCountLabel();

    }

    private Task getTaskAtFilteredIndex(int index) {
        String filterType = (String) filterCombo.getSelectedItem();
        int currentIndex = 0;
        for (Task task : taskData) {
            if (filterType.equals("完了") && !task.isCompleted())
                continue;
            if (filterType.equals("未完了") && task.isCompleted())
                continue;

            if (currentIndex == index) {
                return task;
            }
            currentIndex++;
        }
        return null;
    }

    private void updateCountLabel(){
        int total=taskData.size();
        int completed=0;
        int incomplete=0;

        for (Task task:taskData){
            if (task.isCompleted()){
                completed++;
            }else{
                incomplete++;
            }
        }
        countLabel.setText(String.format("合計 :%d | 完了 :%d |未完了:%d",total,completed,incomplete));

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TodoApp());
    }


class Task {
    private String text;
    private String priority;
    private String deadline;
    private boolean completed;

    public Task(String text, String priority, String deadline) {
        this.text = text;
        this.priority = priority;
        this.deadline = deadline;
        this.completed = false;
    }

    public String getText() {
        return text;
    }

    public String getPriority() {
        return priority;
    }

    public String getDeadline() {
        return deadline;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
}
