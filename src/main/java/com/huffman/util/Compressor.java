package com.huffman.util;

import com.huffman.datastructure.HuffNode;
import com.huffman.datastructure.HuffTree;
import com.huffman.datastructure.LeafNode;

import java.io.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.PriorityQueue;

public class Compressor {
    private static int MAX_FREQUENCIES = 256;
    private int[] frequencies = new int[MAX_FREQUENCIES];
    private long totalBytes = 0;
    private boolean isNull = true; //文件空否
    private String inputPath, outputPath;
    //查表使用的数组
    private int[] codeValues = new int[256];   // 每个字节的二进制编码对应的十进制整数值
    private int[] codeLengths = new int[256];  // 每个字节的编码长度

    public Compressor(String inputPath, String outputPath) {
        this.inputPath = inputPath;
        this.outputPath = outputPath;
    }

    //统计频率
    public void getFrequencies() {
        byte[] buffer = new byte[8192];
        int bytesRead;

        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(inputPath))){
            while ((bytesRead = bis.read(buffer)) != -1) {
                for (int i = 0; i <bytesRead; i++) {
                    // byte(-127-128) & 0xFF 转正int
                    int unsignedByte = buffer[i] & 0xFF;
                    frequencies[unsignedByte]++;
                }
                totalBytes += bytesRead;
            }
        } catch (IOException e) {
            throw new RuntimeException("Error In Get Frequencies");
        }

        isNull = (totalBytes == 0);
    }

    //建树
    public HuffNode<Byte> buildTree() {
        PriorityQueue<HuffTree<Byte>> priorityQueue = new PriorityQueue<>();
        for (int i = 0; i < MAX_FREQUENCIES; i++) {
            if(frequencies[i] > 0) {
                priorityQueue.add(new HuffTree<>((byte)i, frequencies[i]));
            }
        }

        //如果只有一个字符
        if (priorityQueue.size() == 1) {
            return priorityQueue.poll().getRoot();
        }

        //合并
        while (priorityQueue.size() > 1) {
            HuffTree<Byte> t1 = priorityQueue.poll();
            HuffTree<Byte> t2 = priorityQueue.poll();
            priorityQueue.add(new HuffTree<>(t1.getRoot(), t2.getRoot()));
        }

        return priorityQueue.poll().getRoot();
    }

    //生成范式哈夫曼编码
    private Map<Byte, String> geneCanonical(HuffNode<Byte> root) {
        byte[] Lengths = new byte[MAX_FREQUENCIES];

        //得到码长
        if(root.isLeaf()) {
            //若只有一个节点时设为1
            Lengths[((LeafNode<Byte>) root).getValue() & 0xFF] = 1;
        } else {
            CanonicalHuffman.extractCodeLen(root, 0 ,Lengths);
        }

        Map<Byte, String> codes = CanonicalHuffman.geneCanoCodeTable(Lengths);

        for (Map.Entry<Byte,String> entry : codes.entrySet()) {
            int b = entry.getKey() & 0xFF;
            String str = entry.getValue();
            codeLengths[b] = str.length();
            codeValues[b] = Integer.parseInt(str, 2);
        }
        return codes;
    }

    //写入文件
    private void writeCompressedFile(Map<Byte, String> codes, ProgressCallback callback) {
        try (FileOutputStream fileOutputStream = new FileOutputStream(outputPath);
             BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(fileOutputStream);
             DataOutputStream dataOutputStream = new DataOutputStream(bufferedOutputStream);
             BitOutputStream bitOutputStream = new BitOutputStream(dataOutputStream)) {

            //总字节数
            dataOutputStream.writeLong(totalBytes);
            //码长表（范式哈夫曼）
            byte[] Lengths = new byte[256];
            for (Map.Entry<Byte, String> entry : codes.entrySet()) {
                //获取
                Lengths[entry.getKey() & 0xFF] = (byte) entry.getValue().length();
            }
            for (int i = 0; i < MAX_FREQUENCIES; i++) {
                //按byte写入
                dataOutputStream.writeByte(Lengths[i]);
            }
            dataOutputStream.flush();

            byte[] buffer = new byte[8192];
            int bytesRead;
            long processedBytes = 0;
            long lastPercent = -1;

            try (BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(inputPath))) {
                while((bytesRead = bufferedInputStream.read(buffer)) != -1) {
                    for (int i = 0; i < bytesRead; i++) {
                        int b = buffer[i] & 0xFF;
                        bitOutputStream.writeCode(codeValues[b], codeLengths[b]);
                    }

                    processedBytes += bytesRead;

                    if (callback != null) {
                        int currentPercent = (int) ((double) processedBytes / totalBytes * 100);
                        if (currentPercent != lastPercent) {
                            lastPercent = currentPercent;
                            callback.onProgress(processedBytes, totalBytes);
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error In Compressor Writing");
        }
    }

    //辅助
    public boolean isFileNull() {return isNull; }

    //调用
    public void compress() {
        compress(null);
    }
    public void compress(ProgressCallback callback) {
        //得到频率
        getFrequencies();
        //判空
        if(isNull) return;
        //建哈夫曼树
        HuffNode<Byte> root = buildTree();
        //生成范式哈夫曼表
        Map<Byte, String> codes = geneCanonical(root);
        //压缩写入
        writeCompressedFile(codes, callback);
    }

    //接口用于进度显示
    public interface ProgressCallback {
        // 传已处理字节数
        void onProgress(long processedBytes, long totalBytes);
    }

}
