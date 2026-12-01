package com.huffman.util;

import com.huffman.datastructure.HuffNode;
import com.huffman.datastructure.IntlNode;
import com.huffman.datastructure.LeafNode;

import java.io.*;
import java.util.Map;

public class Decompressor {
    private static int MAX_FREQUENCIES = 256;
    private long totalBytes = 0;
    private byte[] codeLengths = new byte[256];
    private String inputPath, outputPath;

    public Decompressor(String inputPath, String outputPath){
        this.inputPath = inputPath;
        this.outputPath = outputPath;
    }

    //读取文件头部的压缩信息
    private void readHeader() {
        try(DataInputStream dataInputStream = new DataInputStream(
                new BufferedInputStream(new FileInputStream(inputPath)))){

            totalBytes = dataInputStream.readLong();
            //读范式哈夫曼码长表
            for (int i = 0; i < MAX_FREQUENCIES; i++) {
                codeLengths[i] = dataInputStream.readByte();
            }
        } catch (IOException e) {
            throw new RuntimeException("Error In Reading File");
        }
    }

    //根据范式哈夫曼生成表并重建树
    private HuffNode<Byte> rebuildTree() {
        Map<Byte, String> codes = CanonicalHuffman.geneCanoCodeTable(codeLengths);
        return CanonicalHuffman.rebuildTree(codes);
    }

    //解码并写文件
    private void decodeWrite(HuffNode<Byte> root) {
        try (BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(inputPath));
             FileOutputStream fileOutputStream = new FileOutputStream(outputPath);
             BitInputStream bitInputStream = new BitInputStream(bufferedInputStream)){

            //跳过编码信息
            long skipBytes = 8 + MAX_FREQUENCIES;
            long skipped = 0;
            while (skipped < skipBytes) {
                long s = bufferedInputStream.skip(skipBytes - skipped);
                if (s <= 0) break;
                skipped += s;
            }

            byte[] buffer = new byte[8192];
            int bufferIdx = 0;

            HuffNode<Byte> current = root;
            long decodeBytes = 0;

            //解码
            while (decodeBytes < totalBytes) {
                int bit = bitInputStream.readBit();
                if (bit == -1) break;

                //按树走
                if(bit == 0){
                    current = ((IntlNode<Byte>) current).getLeftChild();
                } else {
                    current = ((IntlNode<Byte>) current).getRightChild();
                }

                //是叶子节点时获取值 解码写入
                if(current.isLeaf()) {
                    buffer[bufferIdx++] = ((LeafNode<Byte>) current).getValue();
                    decodeBytes++;

                    if (bufferIdx == buffer.length){
                        fileOutputStream.write(buffer);
                        bufferIdx = 0;
                    }
                    current = root; //重置回root
                }
            }
            //写完
            if (bufferIdx > 0) {
                fileOutputStream.write(buffer, 0 ,bufferIdx);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error In Decoding And Writing");
        }
    }

    public void decompress() {
        readHeader();
        if(totalBytes == 0) {
            return;
        }
        HuffNode<Byte> root = rebuildTree();
        decodeWrite(root);
    }
}
