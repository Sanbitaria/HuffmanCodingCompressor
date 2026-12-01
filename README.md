# HuffmanCodingCompressor

基于范式哈夫曼编码的文件压缩 / 解压工具，Java 21 + Swing，零第三方依赖。

## 项目结构

```text
HuffmanCodingCompressor/
├── src/main/
│   ├── java/com/huffman/
│   │   ├── datastructure/  哈夫曼树的数据结构
│   │   │   ├── HuffNode.java
│   │   │   ├── IntlNode.java
│   │   │   ├── LeafNode.java
│   │   │   └── HuffTree.java
│   │   ├── util/           压缩与解压核心
│   │   │   ├── BitInputStream.java
│   │   │   ├── BitOutputStream.java
│   │   │   ├── CanonicalHuffman.java
│   │   │   ├── Compressor.java
│   │   │   └── Decompressor.java
│   │   └── gui/            Swing 图形界面
│   │       └── HuffmanGUI.java
│   └── resources/META-INF/
│       └── MANIFEST.MF
├── pom.xml                 Maven 构建配置
├── build_exe.sh            jpackage 打包脚本
├── package_exe.bat         同上，Windows 批处理
├── .gitignore
├── .gitattributes
├── LICENSE
└── README.md
```
