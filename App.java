package com.example.vocabquiz;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    private QuizManager quizManager = new QuizManager();

    private TextField countField;
    private Label setupMessageLabel;
    private Label progressLabel;
    private Label questionLabel;
    private Label hintLabel;
    private Label feedbackLabel;
    private TextField answerField;
    private CheckBox hintCheckBox;
    private Button submitBtn;
    private Button nextBtn;
    private TextArea resultArea;

    private boolean waitingForNext = false;

    @Override
    public void start(Stage stage) {
        // ===== 左側面板（VBox）：標題、圖片、題數設定 =====
        VBox leftPane = new VBox(12);
        leftPane.setAlignment(Pos.TOP_CENTER);
        leftPane.setPadding(new Insets(20));
        leftPane.getStyleClass().add("card-panel");
        leftPane.setPrefWidth(230);

        Label titleLabel = new Label("單字測驗挑戰");
        titleLabel.getStyleClass().add("title-label");

        ImageView imageView = new ImageView();
        try {
            var imgStream = getClass().getResourceAsStream("/images/quiz.png");
            if (imgStream != null) {
                Image img = new Image(imgStream);
                imageView.setImage(img);
                imageView.setFitWidth(120);
                imageView.setPreserveRatio(true);
            }
        } catch (Exception e) {
            System.out.println("提醒：找不到 /images/quiz.png，請確認圖片路徑。");
        }

        GridPane setupGrid = new GridPane();
        setupGrid.setHgap(8);
        setupGrid.setVgap(8);
        setupGrid.setAlignment(Pos.CENTER);

        Label countLabel = new Label("測驗題數 (1-" + quizManager.getTotalAvailableWords() + "):");
        countField = new TextField("10");
        countField.setPrefWidth(60);
        setupGrid.add(countLabel, 0, 0);
        setupGrid.add(countField, 1, 0);

        Button startBtn = new Button("開始 / 重新測驗");
        startBtn.getStyleClass().add("primary-button");

        setupMessageLabel = new Label("");
        setupMessageLabel.getStyleClass().add("error-label");
        setupMessageLabel.setWrapText(true);

        leftPane.getChildren().addAll(titleLabel, imageView, setupGrid, startBtn, setupMessageLabel);

        // ===== 右側面板（VBox）：測驗作答區 =====
        VBox rightPane = new VBox(12);
        rightPane.setPadding(new Insets(20));
        rightPane.getStyleClass().add("card-panel");
        rightPane.setPrefWidth(360);

        progressLabel = new Label("請點擊「開始 / 重新測驗」");
        progressLabel.getStyleClass().add("progress-label");

        questionLabel = new Label("準備好了嗎？");
        questionLabel.getStyleClass().add("question-label");

        hintCheckBox = new CheckBox("顯示首字母提示");
        hintLabel = new Label("");
        hintLabel.getStyleClass().add("hint-label");

        GridPane answerGrid = new GridPane();
        answerGrid.setHgap(10);
        answerGrid.setVgap(10);
        answerGrid.setAlignment(Pos.CENTER_LEFT);

        Label inputLabel = new Label("輸入英文：");
        answerField = new TextField();
        answerField.setPromptText("輸入後按 Enter 或點送出");
        answerField.setPrefWidth(210);
        answerField.setDisable(true);

        answerGrid.add(inputLabel, 0, 0);
        answerGrid.add(answerField, 1, 0);

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_LEFT);
        submitBtn = new Button("送出答案");
        submitBtn.getStyleClass().add("primary-button");
        submitBtn.setDisable(true);

        nextBtn = new Button("下一題");
        nextBtn.getStyleClass().add("secondary-button");
        nextBtn.setDisable(true);
        buttonBox.getChildren().addAll(submitBtn, nextBtn);

        feedbackLabel = new Label("");
        feedbackLabel.setWrapText(true);
        feedbackLabel.getStyleClass().add("feedback-label");

        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefRowCount(6);
        resultArea.setPromptText("測驗結束後，這裡會顯示成績與答錯的單字...");

        rightPane.getChildren().addAll(
                progressLabel, questionLabel, hintCheckBox, hintLabel,
                answerGrid, buttonBox, feedbackLabel, resultArea
        );

        // ===== 外層佈局（HBox）=====
        HBox root = new HBox(20, leftPane, rightPane);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("root-pane");

        // ===== 事件綁定 =====
        startBtn.setOnAction(e -> handleStartQuiz());
        submitBtn.setOnAction(e -> handleSubmitAnswer());
        nextBtn.setOnAction(e -> handleNextQuestion());

        answerField.setOnAction(e -> {
            if (waitingForNext) {
                handleNextQuestion();
            } else {
                handleSubmitAnswer();
            }
        });

        hintCheckBox.setOnAction(e -> updateHintDisplay());

        Scene scene = new Scene(root, 660, 480);
        var cssUrl = getClass().getResource("/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("JavaFX 單字測驗");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private void handleStartQuiz() {
        setupMessageLabel.setText("");
        try {
            int count = Integer.parseInt(countField.getText().trim());
            quizManager.startQuiz(count);

            resultArea.clear();
            feedbackLabel.setText("");
            waitingForNext = false;
            answerField.setDisable(false);
            submitBtn.setDisable(false);
            nextBtn.setDisable(true);
            showCurrentQuestion();
            answerField.requestFocus();
        } catch (NumberFormatException ex) {
            setupMessageLabel.setText("錯誤：題數請輸入整數數字！");
        } catch (IllegalArgumentException ex) {
            setupMessageLabel.setText(ex.getMessage());
        }
    }

    private void showCurrentQuestion() {
        Word current = quizManager.getCurrentWord();
        if (current != null) {
            progressLabel.setText("第 " + quizManager.getCurrentQuestionNumber()
                    + " / " + quizManager.getTotalQuestions() + " 題　|　目前得分：" + quizManager.getScore());
            questionLabel.setText("中文意思：" + current.getChinese());
            answerField.clear();
            feedbackLabel.setText("");
            updateHintDisplay();
        }
    }

    private void updateHintDisplay() {
        Word current = quizManager.getCurrentWord();
        if (hintCheckBox.isSelected() && current != null && !quizManager.isFinished()) {
            hintLabel.setText("提示：" + current.getHint());
        } else {
            hintLabel.setText("");
        }
    }

    private void handleSubmitAnswer() {
        if (waitingForNext || quizManager.isFinished()) {
            return;
        }
        String input = answerField.getText().trim();
        if (input.isEmpty()) {
            feedbackLabel.setText("請先輸入英文單字再送出！");
            feedbackLabel.setStyle("-fx-text-fill: #d97706;");
            return;
        }

        Word current = quizManager.getCurrentWord();
        boolean isCorrect = quizManager.checkCurrentAnswer(input);

        if (isCorrect) {
            feedbackLabel.setText("答對了！ " + current.toString());
            feedbackLabel.setStyle("-fx-text-fill: #16a34a;");
        } else {
            feedbackLabel.setText("答錯了！正確答案是：" + current.getEnglish() + "（" + current.getChinese() + "）");
            feedbackLabel.setStyle("-fx-text-fill: #dc2626;");
        }

        waitingForNext = true;
        submitBtn.setDisable(true);
        nextBtn.setDisable(false);
        progressLabel.setText("第 " + quizManager.getCurrentQuestionNumber()
                + " / " + quizManager.getTotalQuestions() + " 題　|　目前得分：" + quizManager.getScore());
    }

    private void handleNextQuestion() {
        quizManager.nextQuestion();
        waitingForNext = false;

        if (quizManager.isFinished()) {
            finishQuiz();
        } else {
            submitBtn.setDisable(false);
            nextBtn.setDisable(true);
            showCurrentQuestion();
            answerField.requestFocus();
        }
    }

    private void finishQuiz() {
        progressLabel.setText("測驗結束！");
        questionLabel.setText("最終得分：" + quizManager.getScore() + " / " + quizManager.getTotalQuestions());
        hintLabel.setText("");
        answerField.setDisable(true);
        submitBtn.setDisable(true);
        nextBtn.setDisable(true);

        StringBuilder sb = new StringBuilder();
        sb.append("測驗完成！總分：")
                .append(quizManager.getScore())
                .append(" / ")
                .append(quizManager.getTotalQuestions())
                .append("\n\n");

        if (quizManager.getWrongWords().isEmpty()) {
            sb.append("太強了！全部答對，沒有錯題！");
        } else {
            sb.append("答錯的單字如下：\n");
            for (Word w : quizManager.getWrongWords()) {
                sb.append("- ").append(w.toString()).append("\n");
            }
        }
        resultArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
