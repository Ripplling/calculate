package org.example;

import java.util.Objects;

/**
 * 表达式树的节点类
 * 用于表示四则运算表达式的抽象语法树（AST）
 * 支持的操作：数字节点、运算符节点（+、-、×、÷）
 */
public class ExpressionNode {
    private String value;            // 节点值（数字或运算符）
    private ExpressionNode left;     // 左子树
    private ExpressionNode right;    // 右子树
    private boolean isOperator;      // 是否为运算符节点

    /**
     * 构造函数：创建数字节点
     * @param value 数字值（如 "5", "3/4", "2'1/2"）
     */
    public ExpressionNode(String value) {
        this.value = value;
        this.isOperator = false; // 数字节点不是运算符
    }

    /**
     * 构造函数：创建运算符节点
     * @param operator 运算符（"+", "-", "×", "÷"）
     * @param left 左操作数表达式
     * @param right 右操作数表达式
     */
    public ExpressionNode(String operator, ExpressionNode left, ExpressionNode right) {
        this.value = operator;
        this.left = left;
        this.right = right;
        this.isOperator = true; // 运算符节点
    }

    /**
     * 深拷贝构造函数
     * 创建当前节点的完全独立副本
     * @param other 要拷贝的节点
     */
    public ExpressionNode(ExpressionNode other) {
        this.value = other.value;
        this.isOperator = other.isOperator;
        // 递归拷贝子树
        if (other.left != null) {
            this.left = new ExpressionNode(other.left);
        }
        if (other.right != null) {
            this.right = new ExpressionNode(other.right);
        }
    }

    /**
     * 获取表达式的规范化字符串（用于重复检测）
     * 规范化规则：
     * 1. 对于可交换运算符（+、×），对操作数按字典序排序
     * 2. 统一添加括号以确保结构一致
     * 示例： "3+5" 和 "5+3" 都会规范化为 "(3+5)"
     * @return 规范化后的表达式字符串
     */
    public String getNormalizedString() {
        if (!isOperator) {
            return value; // 数字节点直接返回值
        }

        String leftStr = left.getNormalizedString();
        String rightStr = right.getNormalizedString();

        // 对于可交换运算符，对操作数按字典序排序以避免重复
        if (value.equals("+") || value.equals("×")) {
            if (leftStr.compareTo(rightStr) > 0) {
                // 交换操作数确保一致的顺序
                return "(" + rightStr + value + leftStr + ")";
            }
        }

        // 默认情况：保持原顺序但添加括号
        return "(" + leftStr + value + rightStr + ")";
    }

    /**
     * 将表达式转换为可读的显示字符串
     * 根据运算符优先级智能添加括号
     * 示例： "(1 + 2) × 3" 而不是 "1 + 2 × 3"
     * @return 格式化的表达式字符串
     */
    public String toDisplayString() {
        if (!isOperator) {
            return value; // 数字节点直接返回
        }

        String leftStr = left.toDisplayString();
        String rightStr = right.toDisplayString();

        // 根据运算符优先级决定是否添加括号
        // 规则：低优先级运算符的子表达式如果是高优先级运算符，需要加括号
        if (left.isOperator && needsParentheses(left, this)) {
            leftStr = "(" + leftStr + ")";
        }
        if (right.isOperator && needsParentheses(right, this)) {
            rightStr = "(" + rightStr + ")";
        }

        return leftStr + " " + value + " " + rightStr;
    }

    /**
     * 判断子表达式是否需要括号
     * 优先级规则：× ÷ > + -
     * @param child 子节点
     * @param parent 父节点
     * @return 如果需要括号返回true，否则返回false
     */
    private boolean needsParentheses(ExpressionNode child, ExpressionNode parent) {
        int childPriority = getOperatorPriority(child.value);
        int parentPriority = getOperatorPriority(parent.value);

        // 子表达式优先级低于父表达式时需要括号
        if (childPriority < parentPriority) {
            return true;
        }

        // 相同优先级时，根据结合性决定
        // 减法和除法不是完全可交换的，需要保持顺序
        if (childPriority == parentPriority) {
            if (parent.value.equals("-") || parent.value.equals("÷")) {
                return child == parent.right; // 右操作数需要括号
            }
        }

        return false;
    }

    /**
     * 获取运算符优先级
     * 优先级数值越高，优先级越高
     * @param op 运算符
     * @return 优先级数值
     */
    private int getOperatorPriority(String op) {
        switch (op) {
            case "+": case "-":
                return 1; // 低优先级
            case "×": case "÷":
                return 2; // 高优先级
            default:
                return 0; // 数字
        }
    }

    public String getValue() {
        return value;
    }


    public ExpressionNode getLeft() {
        return left;
    }


    public ExpressionNode getRight() {
        return right;
    }


    public boolean isOperator() {
        return isOperator;
    }



    /**
     * 判断两个表达式节点是否相等（基于规范化字符串）
     * @param obj 要比较的对象
     * @return 如果规范化后相等返回true，否则返回false
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        ExpressionNode that = (ExpressionNode) obj;
        return Objects.equals(getNormalizedString(), that.getNormalizedString());
    }

    /**
     * 基于规范化字符串计算哈希值
     * @return 哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(getNormalizedString());
    }
}