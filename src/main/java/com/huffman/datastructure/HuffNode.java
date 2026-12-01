package com.huffman.datastructure;

//基于教材
public abstract class HuffNode<E> {
    //权重（频率）
    public abstract int getWeight();
    public abstract boolean isLeaf();
}
