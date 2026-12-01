package com.huffman.util;
import java.io.IOException;
import java.io.InputStream;

//按位读
public class BitInputStream implements AutoCloseable{
    private InputStream inputStream;
    private int currentByte;
    private int numBitsRemaining;

    public BitInputStream(InputStream inputStream){
        this.inputStream = inputStream;
        this.currentByte = 0;
        this.numBitsRemaining = 0;
    }

    public int readBit() throws IOException {
        if (numBitsRemaining == 0) {
            currentByte = inputStream.read();
            if (currentByte == -1) {
                return -1; //EOF
            }
            numBitsRemaining = 8;
        }

        numBitsRemaining--;

        return (currentByte >> numBitsRemaining) & 1;
    }

    @Override
    public void close() throws IOException {
        inputStream.close();
    }
}
