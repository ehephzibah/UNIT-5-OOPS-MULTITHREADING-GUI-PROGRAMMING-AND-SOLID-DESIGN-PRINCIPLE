import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;


class Question {
    private String question;
    private String[] options;
    private int correctIndex;

    public Question(String question, String[] options, int correctIndex) {
        this.question = question;
        this.options = options;
        this.correctIndex = correctIndex;
    }

    public String getQuestion() { return question; }
    public String[] getOptions() { return options; }
    public int getCorrectIndex() { return correctIndex; }
}


class QuizService {
    private List<Question> questions;
    private int score = 0;

    public QuizService(List<Question> questions) {
        this.questions = questions;
    }

    public Question getQuestion(int index) {
        return questions.get(index);
    }

    public void checkAnswer(int index, int selected) {
        if (questions.get(index).getCorrectIndex() == selected) {
            score++;
        }
    }

    public int getScore() { return score; }
    public int getTotalQuestions() { return questions.size(); }
}


class TimerThread extends Thread {
    private int time;
    private JLabel label;
    private Runnable onTimeout;

    public TimerThread(int time, JLabel label, Runnable onTimeout) {
        this.time = time;
        this.label = label;
        this.onTimeout = onTimeout;
    }

    public void run() {
        try {
            while (time >= 0) {
                final int t = time;
                SwingUtilities.invokeLater(() -> label.setText("Time: " + t));
                Thread.sleep(1000);
                time--;
            }
            onTimeout.run();
        } catch (InterruptedException e) {
            System.out.println("Timer stopped");
        }
    }
}


class QuizUI extends JFrame {
    private QuizService service;
    private int currentIndex = 0;

    private JLabel questionLabel = new JLabel();
    private JRadioButton[] options = new JRadioButton[4];
    private ButtonGroup group = new ButtonGroup();
    private JButton nextBtn = new JButton("Next");
    private JLabel timerLabel = new JLabel("Time: 10");

    private TimerThread timerThread;

    public QuizUI(QuizService service) {
        this.service = service;

        setTitle("Quiz App");
        setSize(500, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        top.add(timerLabel);
        add(top, BorderLayout.NORTH);


        JPanel center = new JPanel(new GridLayout(5,1));
        center.add(questionLabel);

        for (int i = 0; i < 4; i++) {
            options[i] = new JRadioButton();
            group.add(options[i]);
            center.add(options[i]);
        }

        add(center, BorderLayout.CENTER);


        add(nextBtn, BorderLayout.SOUTH);

        nextBtn.addActionListener(e -> nextQuestion());

        loadQuestion();
        setVisible(true);
    }

    private void loadQuestion() {
        if (timerThread != null) timerThread.interrupt();

        if (currentIndex >= service.getTotalQuestions()) {
            showResult();
            return;
        }

        Question q = service.getQuestion(currentIndex);
        questionLabel.setText(q.getQuestion());

        String[] opts = q.getOptions();
        for (int i = 0; i < 4; i++) {
            options[i].setText(opts[i]);
            options[i].setSelected(false);
        }


        timerThread = new TimerThread(10, timerLabel, () -> {
            SwingUtilities.invokeLater(this::nextQuestion);
        });
        timerThread.start();
    }

    private void nextQuestion() {
        int selected = -1;

        for (int i = 0; i < 4; i++) {
            if (options[i].isSelected()) {
                selected = i;
            }
        }

        if (selected != -1) {
            service.checkAnswer(currentIndex, selected);
        }

        currentIndex++;
        loadQuestion();
    }

    private void showResult() {
        JOptionPane.showMessageDialog(this,
                "Score: " + service.getScore() + "/" + service.getTotalQuestions());
        System.exit(0);
    }
}


public class Main {
    public static void main(String[] args) {

        List<Question> questions = Arrays.asList(
                new Question("Java is?", new String[]{"Language","OS","DB","Browser"}, 0),
                new Question("OOP stands for?", new String[]{
                        "Object Oriented Programming","Only One Program",
                        "Open Office Project","None"}, 0),
                new Question("Swing is used for?", new String[]{
                        "GUI","Database","Networking","AI"}, 0)
        );

        QuizService service = new QuizService(questions);
        new QuizUI(service);
    }
}