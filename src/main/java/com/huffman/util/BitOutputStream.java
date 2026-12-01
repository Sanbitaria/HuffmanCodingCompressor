package com.huffman.util;
import java.io.*;

//按位输出
public class BitOutputStream implements AutoCloseable {
    private OutputStream outputStream;
    private int currentByte;
    private int numBitsFilled;

    public BitOutputStream(OutputStream outputStream) {
        this.outputStream = outputStream;
        this.currentByte = 0;
        this.numBitsFilled = 0;
    }

    //单位写入
    public void writeBit(int bit) throws IOException {
        if (bit != 0 && bit !=1){
            throw new IllegalArgumentException("illegal input bit");
        }

        currentByte = (currentByte << 1) | bit;
        numBitsFilled++;

        if (numBitsFilled == 8) {
            outputStream.write(currentByte);
            currentByte = 0;
            numBitsFilled = 0;
        }
    }

    //多位
    public void writeCode(int value, int length) throws IOException {
        for (int i = length - 1; i >= 0; i--) {
            // 提取出指定位
            int bit = (value >> i) & 1;
            currentByte = (currentByte << 1) | bit;
            numBitsFilled++;

            if (numBitsFilled == 8) {
                outputStream.write(currentByte);
                currentByte = 0;
                numBitsFilled = 0;
            }
        }
    }

    //重写AutoCloseable的close函数
    @Override
    public void close() throws IOException {
        //补零
        if(numBitsFilled > 0) {
            currentByte = currentByte << (8 - numBitsFilled);
            outputStream.write(currentByte);
        }
        outputStream.close();
    }
}
