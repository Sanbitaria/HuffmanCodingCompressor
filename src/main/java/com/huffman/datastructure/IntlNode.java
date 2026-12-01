package com.huffman.datastructure;

//基于教材
public class IntlNode<E> extends HuffNode<E> {
    private HuffNode<E> leftChild;
    private HuffNode<E> rightChild;
    private int weight;

    public IntlNode(){}

    public IntlNode(HuffNode<E> leftChild, HuffNode<E> rightChild) {
        this.leftChild = leftChild;
        this.rightChild = rightChild;
        this.weight = leftChild.getWeight() + rightChild.getWeight();
    }

    @Override
    public int getWeight() {
        return weight;
    }

    @Override
    public boolean isLeaf() {
        return false;
    }

    public HuffNode<E> getLeftChild() {
        return leftChild;
    }

    public HuffNode<E> getRightChild() {
        return rightChild;
    }

    public void setLeftChild(HuffNode<E> b) {
        this.leftChild = b;
    }

    public void setRightChild(HuffNode<E> b) {
        this.rightChild = b;
    }
}
