# HuffmanCodingCompressor

基于范式哈夫曼编码的文件压缩 / 解压工具，Java 21 + Swing，零第三方依赖。

## 项目结构

```text
HuffmanCodingCompressor/
├── src/
│   └── main/
│       ├── java/com/huffman/
│       │   ├── datastructure/          哈夫曼树的数据结构
│       │   │   ├── HuffNode.java       节点抽象基类，实现 Comparable 供优先队列使用
│       │   │   ├── IntlNode.java       内部节点，持有左右子节点
│       │   │   ├── LeafNode.java       叶子节点，持有字节值与频率
│       │   │   └── HuffTree.java       树的封装，负责两棵子树合并为新树
│       │   ├── util/                   压缩与解压核心
│       │   │   ├── BitInputStream.java   按位读取
│       │   │   ├── BitOutputStream.java  按位写出，末尾补零对齐字节
│       │   │   ├── CanonicalHuffman.java 范式哈夫曼：码长提取、码表生成、树重建
│       │   │   ├── Compressor.java       两遍扫描：统计频率 -> 建树 -> 编码写出
│       │   │   └── Decompressor.java     读文件头 -> 重建树 -> 逐位解码还原
│       │   └── gui/
│       │       └── HuffmanGUI.java      Swing 界面：文件选择、进度条、实时统计
│       └── resources/
│           └── META-INF/
│               └── MANIFEST.MF         主类声明
├── pom.xml                 Maven 构建配置
├── build_exe.sh            jpackage 打包脚本（便携版 + exe 安装包）
├── package_exe.bat         同上，Windows 批处理版本
├── .gitignore
├── LICENSE
└── README.md
```
