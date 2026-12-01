package com.huffman.datastructure;

//基于教材
public class LeafNode<E> extends HuffNode<E> {
    private E it;    //值
    private int weight;   //权重（频率）

    public LeafNode(E val, int frequency) {
        this.it = val;
        this.weight = frequency;
    }

    @Override
    public int getWeight() {
        return  weight;
    }

    @Override
    public boolean isLeaf() {
        return true;
    }

    public E getValue() {
        return  it;
    }
}
