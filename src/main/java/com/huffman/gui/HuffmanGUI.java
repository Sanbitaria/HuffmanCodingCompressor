package com.huffman.gui;

import com.huffman.util.Compressor;
import com.huffman.util.Decompressor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class HuffmanGUI extends JFrame {
    private JTextField filePathField;
    private JButton browseButton;
    private JTextField outputDirField;
    private JButton browseOutputDirButton;
    private JButton startButton;
    private JRadioButton compressRadio;
    private JRadioButton decompressRadio;

    private JTextArea logArea;
    private JLabel originalSizeLabel;
    private JLabel newSizeLabel;
    private JLabel ratioLabel;
    private JLabel timeLabel;
    private JProgressBar progressBar;

    private File selectedFile;
    private File lastDirectory;

    public HuffmanGUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("哈夫曼文件压缩/解压器");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        lastDirectory = new File(System.getProperty("user.home"));
        initComponents();
    }

    private void initComponents() {
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setBorder(new EmptyBorder(10, 10, 5, 10));

        JPanel filePanel = new JPanel(new BorderLayout(5, 0));
        filePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        filePathField = new JTextField();
        filePathField.setEditable(false);
        browseButton = new JButton("浏览...");
        filePanel.add(new JLabel("目标文件: "), BorderLayout.WEST);
        filePanel.add(filePathField, BorderLayout.CENTER);
        filePanel.add(browseButton, BorderLayout.EAST);

        JPanel outputDirPanel = new JPanel(new BorderLayout(5, 0));
        outputDirPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        outputDirField = new JTextField();
        outputDirField.setEditable(false);
        browseOutputDirButton = new JButton("选择...");
        outputDirPanel.add(new JLabel("输出目录: "), BorderLayout.WEST);
        outputDirPanel.add(outputDirField, BorderLayout.CENTER);
        outputDirPanel.add(browseOutputDirButton, BorderLayout.EAST);

        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        modePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        compressRadio = new JRadioButton("压缩文件", true);
        decompressRadio = new JRadioButton("解压文件");
        ButtonGroup group = new ButtonGroup();
        group.add(compressRadio);
        group.add(decompressRadio);
        modePanel.add(new JLabel("操作模式: "));
        modePanel.add(compressRadio);
        modePanel.add(decompressRadio);

        JPanel controlPanel = new JPanel(new BorderLayout(10, 0));
        controlPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        controlPanel.setBorder(new EmptyBorder(5, 0, 0, 0));

        startButton = new JButton("开始执行");
        startButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        startButton.setPreferredSize(new Dimension(90, 28));
        startButton.setEnabled(false);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setValue(0);
        progressBar.setPreferredSize(new Dimension(0, 28));
        progressBar.setFont(new Font("微软雅黑", Font.BOLD, 12));

        controlPanel.add(startButton, BorderLayout.WEST);
        controlPanel.add(progressBar, BorderLayout.CENTER);

        topContainer.add(filePanel);
        topContainer.add(Box.createVerticalStrut(5));
        topContainer.add(outputDirPanel);
        topContainer.add(modePanel);
        topContainer.add(controlPanel);
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        logArea.setMargin(new Insets(5, 5, 5, 5));
        JScrollPane logScrollPane = new JScrollPane(logArea);
        logScrollPane.setBorder(BorderFactory.createTitledBorder("运行日志"));

        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "数据统计", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("微软雅黑", Font.BOLD, 12)));
        statsPanel.setPreferredSize(new Dimension(230, 0));

        originalSizeLabel = createStatLabel("原文件大小: --");
        newSizeLabel = createStatLabel("新文件大小: --");
        ratioLabel = createStatLabel("压 缩 率: --");
        timeLabel = createStatLabel("耗    时: --");

        statsPanel.add(Box.createVerticalStrut(20));
        statsPanel.add(originalSizeLabel);
        statsPanel.add(Box.createVerticalStrut(15));
        statsPanel.add(newSizeLabel);
        statsPanel.add(Box.createVerticalStrut(15));
        statsPanel.add(ratioLabel);
        statsPanel.add(Box.createVerticalStrut(15));
        statsPanel.add(timeLabel);

        bottomPanel.add(logScrollPane, BorderLayout.CENTER);
        bottomPanel.add(statsPanel, BorderLayout.EAST);

        add(topContainer, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.CENTER);

        browseButton.addActionListener(e -> chooseFile());
        browseOutputDirButton.addActionListener(e -> chooseOutputDir());
        startButton.addActionListener(e -> executeTask());
    }

    private JLabel createStatLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void chooseFile() {
        JFileChooser fileChooser = new JFileChooser(lastDirectory);
        fileChooser.setDialogTitle("选择文件");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            lastDirectory = selectedFile.getParentFile();

            filePathField.setText(selectedFile.getAbsolutePath());
            outputDirField.setText(selectedFile.getParent());
            startButton.setEnabled(true);

            if (selectedFile.getName().endsWith(".huff")) {
                decompressRadio.setSelected(true);
            } else {
                compressRadio.setSelected(true);
            }

            logArea.setText("已选择文件: " + selectedFile.getName() + "\n");
            originalSizeLabel.setText("原文件大小: " + formatSize(selectedFile.length()));
            newSizeLabel.setText("新文件大小: --");
            ratioLabel.setText("压 缩 率: --");
            timeLabel.setText("耗    时: --");

            progressBar.setValue(0);
        }
    }

    private void chooseOutputDir() {
        File currentDir = outputDirField.getText().isEmpty() ? lastDirectory : new File(outputDirField.getText());
        JFileChooser dirChooser = new JFileChooser(currentDir);
        dirChooser.setDialogTitle("选择输出目录");
        dirChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (dirChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            outputDirField.setText(dirChooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void executeTask() {
        if (selectedFile == null) return;

        boolean isCompress = compressRadio.isSelected();
        String outputDir = outputDirField.getText();
        if (outputDir == null || outputDir.isEmpty()) {
            outputDir = selectedFile.getParent();
        }

        File outputFile;
        if (isCompress) {
            outputFile = new File(outputDir, selectedFile.getName() + ".huff");
        } else {
            String name = selectedFile.getName();
            if (name.endsWith(".huff")) name = name.substring(0, name.length() - 5);
            outputFile = new File(outputDir, name );
        }

        final String finalOutputPath = outputFile.getAbsolutePath();

        if (outputFile.exists()) {
            int result = JOptionPane.showConfirmDialog(this,
                    "文件已存在，是否覆盖？\n" + finalOutputPath, "警告", JOptionPane.YES_NO_OPTION);
            if (result != JOptionPane.YES_OPTION) return;
        }

        // UI 状态锁定
        startButton.setEnabled(false);
        browseButton.setEnabled(false);
        browseOutputDirButton.setEnabled(false);
        compressRadio.setEnabled(false);
        decompressRadio.setEnabled(false);
        logArea.setText("");

        // 开始前重置进度条
        progressBar.setValue(0);

        logArea.append("▶ 开始执行 " + (isCompress ? "压缩" : "解压") + " 任务...\n");
        logArea.append("输出路径: " + finalOutputPath + "\n");

        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            long startTime;
            long originalSize;

            @Override
            protected Void doInBackground() throws Exception {
                startTime = System.currentTimeMillis();
                originalSize = selectedFile.length();

                if (isCompress) {
                    new Compressor(selectedFile.getAbsolutePath(), finalOutputPath).compress(
                            (processedBytes, totalBytes) -> {
                                if (totalBytes > 0) {
                                    int percent = (int) ((double) processedBytes / totalBytes * 100);
                                    publish("PROGRESS:" + percent);
                                }
                            }
                    );
                } else {
                    new Decompressor(selectedFile.getAbsolutePath(), finalOutputPath).decompress();
                }
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                String latestProgress = null;
                for (String msg : chunks) {
                    if (msg.startsWith("PROGRESS:")) {
                        latestProgress = msg;
                    } else {
                        logArea.append(msg + "\n");
                    }
                }
                if (latestProgress != null) {
                    int percent = Integer.parseInt(latestProgress.split(":")[1]);
                    percent = Math.max(0, Math.min(100, percent));
                    progressBar.setValue(percent);
                }
            }

            @Override
            protected void done() {
                startButton.setEnabled(true);
                browseButton.setEnabled(true);
                browseOutputDirButton.setEnabled(true);
                compressRadio.setEnabled(true);
                decompressRadio.setEnabled(true);

                try {
                    get();
                    progressBar.setValue(100);

                    long timeCost = System.currentTimeMillis() - startTime;
                    long newSize = outputFile.length();

                    originalSizeLabel.setText("原文件大小: " + formatSize(originalSize));
                    newSizeLabel.setText("新文件大小: " + formatSize(newSize));
                    timeLabel.setText(String.format("耗    时: %.2f 秒", timeCost / 1000.0));

                    if (isCompress) {
                        if (originalSize > 0) {
                            double ratio = (1.0 - (double) newSize / originalSize) * 100;
                            ratioLabel.setText(String.format("压 缩 率: %.2f%%", ratio));
                            logArea.append(String.format("\n压缩完成\n", ratio));
                        }
                    } else {
                        ratioLabel.setText("压 缩 率:--");
                        logArea.append("\n解压完成\n");
                    }
                } catch (InterruptedException | ExecutionException e) {
                    progressBar.setValue(0);
                    Throwable cause = e.getCause();
                    String errorMsg = cause != null ? cause.getMessage() : e.getMessage();
                    logArea.append("\n任务失败: " + errorMsg + "\n");
                    JOptionPane.showMessageDialog(HuffmanGUI.this,
                            "执行失败: \n" + errorMsg, "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    private String formatSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        return String.format("%.2f MB", size / (1024.0 * 1024.0));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HuffmanGUI().setVisible(true);
        });
    }
}