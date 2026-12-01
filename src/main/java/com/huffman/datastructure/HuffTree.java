package com.huffman.datastructure;

//基于教材
public class HuffTree<E> implements Comparable<HuffTree<E>> {
    private HuffNode<E> root;

    //根据叶子构造
    public HuffTree(E val, int frequency) {
        this.root = new LeafNode<E>(val, frequency);
    }

    //根据内部节点构造 合并
    public HuffTree(HuffNode<E> left, HuffNode<E> right) {
        this.root = new IntlNode<>(left, right);
    }

    public HuffNode<E> getRoot() {
        return root;
    }

    public int getWeight(){
        return root.getWeight();
    }

    //该方法会在使用Java的PriorityQueue（min heap)时于内部调用 自动将较小者排在前
    @Override
    public int compareTo(HuffTree<E> other) {
        return Integer.compare(this.getWeight(),other.getWeight());
    }
}
