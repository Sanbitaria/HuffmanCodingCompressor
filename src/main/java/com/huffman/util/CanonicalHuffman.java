package com.huffman.util;

import com.huffman.datastructure.HuffNode;
import com.huffman.datastructure.IntlNode;
import com.huffman.datastructure.LeafNode;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

//因频率表和编码表有解码时可能不唯一且占用空间大的问题
//使用范式哈夫曼编码
public class CanonicalHuffman {
    static int MAX_FREQUENCIES = 256;
    //递归从树得到码长
    public static void extractCodeLen(HuffNode<Byte> node, int depth, byte[] codeLengths) {
        if (node == null) return;

        if(node.isLeaf()) {
            //存入对应字符码长
            //0xFF 将byte（-128-127）转为 int（0-255）
            //强制最低深度为1
            codeLengths[((LeafNode<Byte>) node).getValue() & 0xFF] = (byte) Math.max(1, depth);
            return;
        }
        IntlNode<Byte> intlNode = (IntlNode<Byte>) node;
        extractCodeLen(intlNode.getLeftChild(), depth + 1, codeLengths);
        extractCodeLen(intlNode.getRightChild(), depth + 1, codeLengths);
    }

    //生成范式哈夫曼表
    public static Map<Byte, String> geneCanoCodeTable(byte[] codeLengths) {
        int maxLength = 0; //最长码长
        int[] bl_count = new int[MAX_FREQUENCIES]; //bit-length-count 每个码长下的字符数
        int[] next_code = new int[MAX_FREQUENCIES];  //对应长度的字符的起始二进制编码
        Map<Byte, String> codes = new HashMap<>();

        //统计每个码长下的字符数
        for(int i = 0; i < MAX_FREQUENCIES; i++) {
            if (codeLengths[i] > 0) {
                bl_count[codeLengths[i]]++;
                if (codeLengths[i] > maxLength) maxLength = codeLengths[i];
            }
        }

        //算法 给出对应长度字符的起始二进制编码
        int code = 0;
        for (int bits = 1; bits <= maxLength; bits++) {
            //移位 原理同哈夫曼树从上到下
            code = (code + bl_count[bits -1 ] << 1);
            next_code[bits] = code;
        }

        //按ASCII码从小到大给出哈夫曼编码 解决频率相等时复原不唯一的问题
        for(int i = 0; i < MAX_FREQUENCIES; i++){
            int len = codeLengths[i];
            if (len != 0 ){
                int val = next_code[len]++;
                StringBuilder codeStr = new StringBuilder(Integer.toBinaryString(val));
                while (codeStr.length() < len ) {
                    codeStr.insert(0, "0");
                }
                codes.put((byte) i, codeStr.toString());
            }
        }
        return codes;
    }

    //从范式哈夫曼编码重建哈夫曼树
    public static HuffNode<Byte> rebuildTree(Map<Byte, String> codes) {
        IntlNode<Byte> root = new IntlNode<>();
        for (Map.Entry<Byte, String> entry : codes.entrySet()) {
            Byte b = entry.getKey();
            String code = entry.getValue();
            //遍历

            //每个字符从root开始向下建立
            HuffNode<Byte> current = root;
            for(int i = 0; i < code.length(); i++) {
                char bit = code.charAt(i);
                boolean isLast = (i == code.length() - 1);

                if (bit == '0') {
                    if (isLast) {
                        //isLast则叶子
                        ((IntlNode<Byte>) current).setLeftChild(new LeafNode<>(b, 0));
                    } else {
                        //分支
                        if (((IntlNode<Byte>) current).getLeftChild() == null) {
                            ((IntlNode<Byte>) current).setLeftChild(new IntlNode<>());
                        }
                        current = ((IntlNode<Byte>) current).getLeftChild();
                    }
                } else { // bit == '1' 同上
                    if (isLast) {
                        ((IntlNode<Byte>) current).setRightChild(new LeafNode<>(b, 0));
                    } else {
                        if (((IntlNode<Byte>) current).getRightChild() == null) {
                            ((IntlNode<Byte>) current).setRightChild(new IntlNode<>());
                        }
                        current = ((IntlNode<Byte>) current).getRightChild();
                    }
                }
            }
        }
        return root;
    }
}
